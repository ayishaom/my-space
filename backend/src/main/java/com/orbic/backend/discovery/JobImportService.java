
package com.orbic.backend.discovery;

import com.orbic.backend.job.Job;
import com.orbic.backend.job.JobDetailsService;
import com.orbic.backend.job.JobRepository;
import com.orbic.backend.job.JobType;
import com.orbic.backend.job.WorkArrangement;
import com.orbic.backend.matching.JobEligibilityService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import tools.jackson.databind.JsonNode;

import java.time.Duration;
import java.time.Instant;
import java.util.Iterator;
import java.util.Locale;

@Service
public class JobImportService {

    private static final Logger log =
        LoggerFactory.getLogger(JobImportService.class);

    private final RemotiveClient client;
    private final JobRepository repository;
    private final JobEligibilityService eligibilityService;
    private final JobDetailsService detailsService;

    private Instant lastImport;

    public JobImportService(
        RemotiveClient client,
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

        // Remotive cooldown: six hours.
        if (lastImport != null &&
            Instant.now().isBefore(
                lastImport.plus(Duration.ofHours(6))
            )) {

            throw new ResponseStatusException(
                HttpStatus.TOO_MANY_REQUESTS,
                "Wait six hours before importing again"
            );
        }

        JsonNode response = client.fetchJobs();

        if (response == null || !response.path("jobs").isArray()) {
            throw new ResponseStatusException(
                HttpStatus.BAD_GATEWAY,
                "Invalid response from job provider"
            );
        }

        lastImport = Instant.now();

        int imported = 0;
        int received = 0;
        int invalid = 0;
        int duplicates = 0;
        int rejected = 0;

        Iterator<JsonNode> jobs =
            response.path("jobs").values().iterator();

        while (jobs.hasNext()) {

            JsonNode item = jobs.next();
            received++;

            String title = getText(item, "title");
            String company = getText(item, "company_name");
            String url = getText(item, "url");
            String location = getText(
                item,
                "candidate_required_location"
            );

            // Validate required fields.
            if (
                title.isBlank() ||
                company.isBlank() ||
                url.isBlank() ||
                !url.startsWith("https://remotive.com/")
            ) {
                invalid++;
                continue;
            }

            // Respect database column lengths.
            if (
                title.length() > 255 ||
                company.length() > 255 ||
                url.length() > 2048
            ) {
                invalid++;
                continue;
            }

            // Avoid duplicate listings.
            if (repository.existsByUrl(url)) {
                duplicates++;
                continue;
            }

            if (location.isBlank()) {
                location = "Remote";
            }

            if (location.length() > 255) {
                location = location.substring(0, 255);
            }

            JobType type = mapJobType(
                getText(item, "job_type")
            );

            String description = getText(
                item,
                "description"
            );

            Job job = new Job(
                title,
                company,
                location,
                type,
                url,
                description,
                "Remotive"
            );

            // Reject irrelevant or senior positions.
            if (!eligibilityService.isEligible(job)) {
                rejected++;
                continue;
            }

            // Populate the new job-details fields.
            job.setExperienceLevel(
                detailsService.determineExperienceLevel(
                    title,
                    type
                )
            );

            job.setWorkArrangement(
                WorkArrangement.REMOTE
            );

            // Remotive does not supply a reliable
            // application deadline in our current importer,
            // so applicationDeadline stays null.

            repository.save(job);
            imported++;
        }

        log.info(
            "Remotive import: received={}, invalid={}, duplicates={}, rejected={}, inserted={}",
            received, invalid, duplicates, rejected, imported
        );

        return imported;
    }

    private String getText(
        JsonNode node,
        String fieldName
    ) {
        JsonNode value = node.path(fieldName);

        if (value.isMissingNode() || value.isNull()) {
            return "";
        }

        return value.asText().trim();
    }

    private JobType mapJobType(String value) {
        return switch (
            value.toLowerCase(Locale.ROOT)
        ) {
            case "full_time" -> JobType.FULL_TIME;
            case "part_time" -> JobType.PART_TIME;
            case "contract", "freelance" -> JobType.CONTRACT;
            case "internship" -> JobType.INTERNSHIP;
            default -> JobType.OTHER;
        };
    }
}
