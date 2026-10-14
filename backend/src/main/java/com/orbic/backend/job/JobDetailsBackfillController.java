
package com.orbic.backend.job;

import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@Profile("dev")
@RequestMapping("/api/dev/jobs")
public class JobDetailsBackfillController {

    private final JobDetailsBackfillService service;

    public JobDetailsBackfillController(
        JobDetailsBackfillService service
    ) {
        this.service = service;
    }

    @PostMapping("/backfill")
    public Map<String, Integer> backfill() {
        return Map.of("updated", service.backfill());
    }
}
