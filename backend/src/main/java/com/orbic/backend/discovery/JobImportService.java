
package com.orbic.backend.discovery;

import tools.jackson.databind.JsonNode;

import com.orbic.backend.job.Job;
import com.orbic.backend.job.JobRepository;
import com.orbic.backend.job.JobType;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.time.Instant;
import java.util.Iterator;

@Service
public class JobImportService {

    private final RemotiveClient client;
    private final JobRepository repository;

    private Instant lastImport;

    public JobImportService(
        RemotiveClient client,
        JobRepository repository
    ) {
        this.client = client;
        this.repository = repository;
    }

    public synchronized int importJobs() {

        if (lastImport != null &&
            Instant.now().isBefore(lastImport.plus(Duration.ofHours(6)))) {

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

        Iterator<JsonNode> jobs = response.path("jobs").values().iterator();

        while (jobs.hasNext()) {

            JsonNode item = jobs.next();

            String title = getText(item, "title");
            String company = getText(item, "company_name");
            String url = getText(item, "url");
            String location = getText(item, "candidate_required_location");

            if (
                title.isBlank() ||
                company.isBlank() ||
                url.isBlank() ||
                !url.startsWith("https://remotive.com/")
            ) {
                continue;
            }

            if (
                title.length() > 255 ||
                company.length() > 255 ||
                url.length() > 2048
            ) {
                continue;
            }

            if (repository.existsByUrl(url)) {
                continue;
            }

            if (location.isBlank()) {
                location = "Remote";
            }

            if (location.length() > 255) {
                location = location.substring(0, 255);
            }

            JobType type = mapJobType(getText(item, "job_type"));

            String description = getText(item, "description");

            Job job = new Job(
                title,
                company,
                location,
                type,
                url,
                description,
                "Remotive"
            );

            repository.save(job);

            imported++;
        }

        return imported;
    }

    private String getText(JsonNode node, String fieldName) {
        JsonNode value = node.path(fieldName);

        if (value.isMissingNode() || value.isNull()) {
            return "";
        }

        return value.asText().trim();
    }

private JobType mapJobType(String value) {
    return switch (value.toLowerCase()) {
        case "full_time" -> JobType.FULL_TIME;
        case "part_time" -> JobType.PART_TIME;
        case "contract", "freelance" -> JobType.CONTRACT;
        case "internship" -> JobType.INTERNSHIP;
        default -> JobType.OTHER;
    };
}
        };
