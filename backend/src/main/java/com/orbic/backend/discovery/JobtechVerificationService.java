package com.orbic.backend.discovery;

import com.orbic.backend.job.Job;
import com.orbic.backend.job.JobRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

@Service
public class JobtechVerificationService {

    private static final Logger log =
        LoggerFactory.getLogger(JobtechVerificationService.class);

    private static final String SOURCE = "Arbetsf\u00f6rmedlingen";
    private static final int BATCH_SIZE = 20;

    private final JobtechClient client;
    private final JobRepository repository;

    private long lastCheckedId = 0L;

    public JobtechVerificationService(
        JobtechClient client,
        JobRepository repository
    ) {
        this.client = client;
        this.repository = repository;
    }

    private List<Job> loadBatch() {
        var page = PageRequest.of(0, BATCH_SIZE);

        List<Job> jobs = repository
            .findBySourceAndActiveTrueAndIdGreaterThanOrderByIdAsc(
                SOURCE, lastCheckedId, page
            );

        if (jobs.isEmpty() && lastCheckedId != 0L) {
            lastCheckedId = 0L;

            jobs = repository
                .findBySourceAndActiveTrueAndIdGreaterThanOrderByIdAsc(
                    SOURCE, lastCheckedId, page
                );
        }

        return jobs;
    }

    private java.util.Optional<String> resolveListingId(Job job) {
        if (!SOURCE.equals(job.getSource())) {
            return java.util.Optional.empty();
        }

        String externalId = job.getExternalId();

        var urlId = JobtechListingId.fromUrl(job.getUrl());

        if (externalId != null && !externalId.isBlank()) {
            if (!externalId.matches("[0-9]+")) {
                return java.util.Optional.empty();
            }

            if (urlId.isPresent()
                && !externalId.equals(urlId.get())) {
                return java.util.Optional.empty();
            }

            return java.util.Optional.of(externalId);
        }

        return urlId;
    }

    public synchronized void verifyJobs() {
        int checked = 0;
        int refreshed = 0;
        int deactivated = 0;
        int skipped = 0;
        int failed = 0;

        for (Job job : loadBatch()) {
            var resolvedId = resolveListingId(job);

            if (resolvedId.isEmpty()) {
                skipped++;
                lastCheckedId = job.getId();
                continue;
            }

            String id = resolvedId.get();

            var existing = repository
                .findBySourceAndExternalId(SOURCE, id);

            if (existing.isPresent()
                && !java.util.Objects.equals(
                    existing.get().getId(), job.getId()
                )) {
                skipped++;
                lastCheckedId = job.getId();
                continue;
            }

            tools.jackson.databind.JsonNode response;
            checked++;

            try {
                response = client.fetchById(id);
            } catch (
                org.springframework.web.client.RestClientResponseException ex
            ) {
                int status = ex.getStatusCode().value();

                if (status == 404 || status == 410) {
                    job.setExternalId(id);
                    job.setActive(false);
                    repository.save(job);

                    deactivated++;
                    lastCheckedId = job.getId();
                    continue;
                }

                failed++;
                log.warn(
                    "JobTech verification stopped: HTTP {}", status
                );
                break;
            } catch (
                org.springframework.web.client.RestClientException ex
            ) {
                failed++;
                log.warn("JobTech verification request failed.");
                break;
            }

            if (response == null
                || !id.equals(response.path("id").asText())
                || !response.path("removed").isBoolean()) {
                failed++;
                log.warn("Unexpected JobTech verification response.");
                break;
            }

            job.setExternalId(id);

            if (response.path("removed").asBoolean()) {
                job.setActive(false);
                deactivated++;
            } else {
                var deadline = JobtechImportService
                    .parseApplicationDeadline(
                        response.path("application_deadline").asText("")
                    );

                if (deadline != null) {
                    job.setApplicationDeadline(deadline);
                }

                refreshed++;
            }

            repository.save(job);
            lastCheckedId = job.getId();
        }

        log.info(
            "JobTech verification: checked={}, refreshed={}, deactivated={}, skipped={}, failed={}",
            checked, refreshed, deactivated, skipped, failed
        );
    }
}
