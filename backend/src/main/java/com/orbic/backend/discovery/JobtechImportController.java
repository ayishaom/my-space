
package com.orbic.backend.discovery;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/jobs")
public class JobtechImportController {

    private final JobtechImportService importService;

    public JobtechImportController(
        JobtechImportService importService
    ) {
        this.importService = importService;
    }

    @PostMapping("/import-sweden")
    public Map<String, Integer> importSwedishJobs() {
        int imported = importService.importJobs();

        return Map.of("imported", imported);
    }
}
