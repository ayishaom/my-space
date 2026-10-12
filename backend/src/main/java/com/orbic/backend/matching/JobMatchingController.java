
package com.orbic.backend.matching;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/jobs")
public class JobMatchingController {

    private final JobMatchingService matchingService;

    public JobMatchingController(
        JobMatchingService matchingService
    ) {
        this.matchingService = matchingService;
    }

    @GetMapping("/matches")
    public List<JobMatch> getMatches() {
        return matchingService.getMatches();
    }
}
