package com.orbic.backend.discovery;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/jobs")
public class JobImportController {

    private final JobImportService importService;

    public JobImportController(JobImportService importService) {
        this.importService = importService;
    }

    @PostMapping("/import")
    public ResponseEntity<Map<String, Integer>> importJobs() {
        int imported = importService.importJobs();
        return ResponseEntity.ok(Map.of("imported", imported));
    }
}