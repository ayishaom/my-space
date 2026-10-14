
package com.orbic.backend.job;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class JobDetailsBackfillService {

    private final JobRepository repository;
    private final JobDetailsService detailsService;

    public JobDetailsBackfillService(
        JobRepository repository,
        JobDetailsService detailsService
    ) {
        this.repository = repository;
        this.detailsService = detailsService;
    }

    @Transactional
    public int backfill() {
        int updated = 0;

        for (Job job : repository.findAll()) {
            boolean changed = false;

            if (job.getExperienceLevel() == null) {
                job.setExperienceLevel(
                    detailsService.determineExperienceLevel(
                        job.getTitle(),
                        job.getType()
                    )
                );
                changed = true;
            }

            if (job.getWorkArrangement() == null) {
                job.setWorkArrangement(
                    detailsService.determineWorkArrangement(
                        job.getTitle(),
                        job.getLocation(),
                        job.getDescription(),
                        job.getSource()
                    )
                );
                changed = true;
            }

            if (changed) {
                updated++;
            }
        }

        return updated;
    }
}
