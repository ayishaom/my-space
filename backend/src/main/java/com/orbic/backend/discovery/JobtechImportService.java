
package com.orbic.backend.discovery;

import com.orbic.backend.job.Job;
import com.orbic.backend.job.JobRepository;
import com.orbic.backend.job.JobType;
import com.orbic.backend.matching.JobEligibilityService;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.orbic.backend.job.JobDetailsService;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.format.DateTimeParseException;

import tools.jackson.databind.JsonNode;

import java.time.Duration;
import java.time.Instant;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.HashSet;
import java.util.Set;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;

@Service
public class JobtechImportService {

    private static final Logger log =
        LoggerFactory.getLogger(JobtechImportService.class);

    private static final Duration COOLDOWN =
        Duration.ofMinutes(30);

    private static final List<String> SEARCH_TERMS = List.of(
        "junior utvecklare",
        "praktik",
        "trainee",
        "junior programmerare",
        "nyexaminerad",
        "systemutvecklare",
        "mjukvaruutvecklare",
        "javautvecklare",
        "frontendutvecklare",
        "backendutvecklare",
        "fullstackutvecklare",
        "junior developer",
        "software engineer",
        "cybersecurity",
        "it support"
    );

    private final JobtechClient client;
    private final JobRepository repository;
    private final JobEligibilityService eligibilityService;
    private final JobDetailsService detailsService;
    private final JobtechVerificationService verificationService;

    private Instant lastImport;

    public JobtechImportService(
        JobtechClient client,
        JobRepository repository,
        JobEligibilityService eligibilityService,
        JobDetailsService detailsService,
        JobtechVerificationService verificationService
    ) {
        this.client = client;
        this.repository = repository;
        this.eligibilityService = eligibilityService;
        this.detailsService = detailsService;
        this.verificationService = verificationService;
    }

    public synchronized int importJobs() {

        if (lastImport != null
            && Duration.between(lastImport, Instant.now())
                .compareTo(COOLDOWN) < 0) {

            throw new ResponseStatusException(
                HttpStatus.TOO_MANY_REQUESTS,
                "Wait 30 minutes before importing Swedish jobs again."
            );
        }

        int imported = 0;
        int received = 0;
        int invalid = 0;
        int repeated = 0;
        int rejected = 0;
        int conflicts = 0;
        int refreshed = 0;

        Set<String> seenIds = new HashSet<>();

        for (String term : SEARCH_TERMS) {

            JsonNode response;

            try {
                response = client.search(term, 40);
            } catch (Exception exception) {
                throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Could not fetch Swedish job listings.",
                    exception
                );
            }

            JsonNode hits = response == null
                ? null
                : response.path("hits");

            if (hits == null || !hits.isArray()) {
                throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Unexpected Jobtech API response."
                );
            }

            Iterator<JsonNode> iterator =
                hits.values().iterator();

            while (iterator.hasNext()) {

                JsonNode hit = iterator.next();
                received++;

                String id = text(hit, "id");
                String title = text(hit, "headline");
                String company = text(
                    hit.path("employer"),
                    "name"
                );

                String description = text(
                    hit.path("description"),
                    "text"
                );

                String municipality = text(
                    hit.path("workplace_address"),
                    "municipality"
                );

                String region = text(
                    hit.path("workplace_address"),
                    "region"
                );

                String location = municipality.isBlank()
                    ? region
                    : municipality;

                if (location.isBlank()) {
                    location = "Sweden";
                } else {
                    location = location + ", Sweden";
                }

                String url = text(hit, "webpage_url");

                if (url.isBlank() && !id.isBlank()) {
                    url =
                        "https://arbetsformedlingen.se/platsbanken/annonser/"
                        + id;
                }

                if (id.isBlank()
                    || title.isBlank()
                    || company.isBlank()
                    || !url.startsWith("https://")
                    || title.length() > 255
                    || company.length() > 255
                    || url.length() > 2048 || id.length() > 255 || location.length() > 255) {
                    invalid++;
                    continue;
                }

                if (!seenIds.add(id)) {
                    repeated++;
                    continue;
                }

                JobType type = determineType(title);

                Job job = new Job(
                    title,
                    company,
                    location,
                    type,
                    url,
                    description,
                    "Arbetsförmedlingen"
                );
                
                job.setExperienceLevel(
    detailsService.determineExperienceLevel(title, type)
);

              job.setWorkArrangement(
                detailsService.determineWorkArrangement(
                    title,
                    location,
                    description,
                    "Arbetsförmedlingen"
                )
);

              String deadlineText = text(hit, "application_deadline");

              if (!deadlineText.isBlank()) {
                try {
                    job.setApplicationDeadline(
                        parseApplicationDeadline(deadlineText)
                     );
                    } catch (DateTimeParseException ignored) {
                      // Leave deadline null if the API provides
                      // an unsupported date format.
    }
}

                if (hit.path("removed").isBoolean()
                    && hit.path("removed").asBoolean()) {
                    job.setActive(false);
                }

                boolean eligible = eligibilityService.isEligible(job);

                if (!eligible) {
                    rejected++;
                }

                job.setExternalId(id);

                Job existingById = repository
                    .findBySourceAndExternalId(
                        job.getSource(), id
                    )
                    .orElse(null);

                Job existingByUrl = repository
                    .findByUrl(url)
                    .orElse(null);

                // Do not merge two different database records.
                if (existingById != null
                    && existingByUrl != null
                    && !java.util.Objects.equals(
                        existingById.getId(),
                        existingByUrl.getId()
                    )) {
                    conflicts++;
                    continue;
                }

                Job existing = existingById != null
                    ? existingById
                    : existingByUrl;

                if (existing != null) {
                    // Protect records belonging to another provider.
                    if (!job.getSource().equals(existing.getSource())) {
                        conflicts++;
                        continue;
                    }

                    // Protect records with a conflicting provider ID.
                    if (existing.getExternalId() != null
                        && !id.equals(existing.getExternalId())) {
                        conflicts++;
                        continue;
                    }

                    existing.updateFrom(job);
                    repository.save(existing);
                    refreshed++;
                } else if (eligible) {
                    repository.save(job);
                    imported++;
                }
            }
        }

        verificationService.verifyJobs();
        lastImport = Instant.now();
        log.info(
            "JobTech import: received={}, invalid={}, repeated={}, rejected={}, conflicts={}, refreshed={}, inserted={}",
            received, invalid, repeated, rejected,
            conflicts, refreshed, imported
        );

        return imported;
    }

    static LocalDate parseApplicationDeadline(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }

        String deadline = value.trim();

        try {
            return LocalDate.parse(deadline);
        } catch (DateTimeParseException ignored) {
            // Try a local timestamp.
        }

        try {
            return LocalDateTime.parse(deadline).toLocalDate();
        } catch (DateTimeParseException ignored) {
            // Try a timestamp with a UTC offset.
        }

        try {
            return OffsetDateTime.parse(deadline).toLocalDate();
        } catch (DateTimeParseException ignored) {
            return null;
        }
    }

    private JobType determineType(String title) {
        String value = title.toLowerCase(Locale.ROOT);

        if (value.contains("praktik")
            || value.contains("intern")) {
            return JobType.INTERNSHIP;
        }

        if (value.contains("graduate")
            || value.contains("trainee")
            || value.contains("nyexaminerad")) {
            return JobType.GRADUATE;
        }

        return JobType.FULL_TIME;
    }

    private String text(JsonNode node, String field) {
        if (node == null) {
            return "";
        }

        JsonNode value = node.path(field);

        if (value.isMissingNode() || value.isNull()) {
            return "";
        }

        return value.asText().trim();
    }
}
