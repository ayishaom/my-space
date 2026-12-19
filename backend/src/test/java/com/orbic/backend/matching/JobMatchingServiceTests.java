
package com.orbic.backend.matching;

import com.orbic.backend.job.Job;
import com.orbic.backend.job.JobRepository;
import com.orbic.backend.job.JobType;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

class JobMatchingServiceTests {

    private final JobMatchingService service =
        new JobMatchingService(
            mock(JobRepository.class),
            new JobEligibilityService()
         );

    @Test
    void internshipWithRelevantSkillsScoresHighly() {
        Job job = new Job(
            "Software Engineer Intern",
            "Example Company",
            "Stockholm, Sweden",
            JobType.INTERNSHIP,
            "https://example.com/job/1",
            "Java Python React PostgreSQL",
            "Test"
        );

        JobMatch result = service.scoreJob(job);

        assertEquals(94, result.score());
        assertTrue(
            result.reasons().contains("Relevant job title")
        );
    }

    @Test
    void seniorRoleScoresLowerThanInternship() {
        Job internship = new Job(
            "Software Engineer Intern",
            "Example Company",
            "Oslo, Norway",
            JobType.INTERNSHIP,
            "https://example.com/job/2",
            "Java Python",
            "Test"
        );

        Job senior = new Job(
            "Senior Software Engineer",
            "Example Company",
            "Oslo, Norway",
            JobType.FULL_TIME,
            "https://example.com/job/3",
            "Java Python",
            "Test"
        );

        assertTrue(
            service.scoreJob(internship).score() >
            service.scoreJob(senior).score()
        );
    }

    @Test
    void unrelatedRoleScoresLow() {
        Job job = new Job(
            "Sales Representative",
            "Example Company",
            "United States",
            JobType.FULL_TIME,
            "Sales and customer service",
            "Sales and customer service",
            "Test"
        );

        assertTrue(service.scoreJob(job).score() <= 20);
    }

    @Test
    void javaDoesNotMatchJavascript() {
        Job job = new Job(
            "Frontend Developer",
            "Example Company",
            "Remote",
            JobType.FULL_TIME,
            "https://example.com/job/4",
            "JavaScript",
            "Test"
        );

        JobMatch result = service.scoreJob(job);

        assertEquals(61, result.score());
    }

    @Test
    void punctuationAndWhitespaceDoNotReduceTitleScore() {
        Job standard = new Job(
            "Software Engineer Intern",
            "Example Company",
            "Stockholm, Sweden",
            JobType.INTERNSHIP,
            "https://example.com/job/standard",
            "Java Python React PostgreSQL",
            "Test"
        );

        Job formatted = new Job(
            "SOFTWARE-ENGINEER   INTERN",
            "Example Company",
            "Stockholm, Sweden",
            JobType.INTERNSHIP,
            "https://example.com/job/formatted",
            "Java Python React PostgreSQL",
            "Test"
        );

        JobMatch standardMatch = service.scoreJob(standard);
        JobMatch formattedMatch = service.scoreJob(formatted);

        assertEquals(standardMatch.score(), formattedMatch.score());
        assertTrue(formattedMatch.reasons().contains("Relevant job title"));
    }
}
