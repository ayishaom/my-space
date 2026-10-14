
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
import java.time.format.DateTimeParseException;

import tools.jackson.databind.JsonNode;

import java.time.Duration;
import java.time.Instant;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;

@Service
public class JobtechImportService {

    private static final Duration COOLDOWN =
        Duration.ofMinutes(30);

    private static final List<String> SEARCH_TERMS = List.of(
        "junior utvecklare",
        "praktik",
        "trainee",
        "junior programmerare",
        "nyexaminerad"
    );

    private final JobtechClient client;
    private final JobRepository repository;
    private final JobEligibilityService eligibilityService;
    private final JobDetailsService detailsService;

    private Instant lastImport;

    public JobtechImportService(
        JobtechClient client,
        JobRepository repository,
        JobEligibilityService eligibilityService,
        JobDetailsService detailsService
    ) {
        this.client = client;
        this.repository = repository;
        this.eligibilityService = eligibilityService;
        this.detailsService = detailsService;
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
                    || url.length() > 2048
                    || repository.existsByUrl(url)) {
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
                        LocalDate.parse(deadlineText)
                     );
                    } catch (DateTimeParseException ignored) {
                      // Leave deadline null if the API provides
                      // an unsupported date format.
    }
}

                if (!eligibilityService.isEligible(job)) {
                    continue;
                }

                repository.save(job);
                imported++;
            }
        }

        lastImport = Instant.now();
        return imported;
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
