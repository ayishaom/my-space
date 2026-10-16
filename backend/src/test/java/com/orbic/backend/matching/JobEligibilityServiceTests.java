
package com.orbic.backend.matching;

import com.orbic.backend.job.Job;
import com.orbic.backend.job.JobType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JobEligibilityServiceTests {

    private final JobEligibilityService service =
        new JobEligibilityService();

    @Test
    void rejectsSeniorAbbreviation() {
        Job job = new Job(
            "ASIC & FPGA Developer - Sr",
            "Example Company",
            "Stockholm, Sweden",
            JobType.FULL_TIME,
            "https://example.com/jobs/1",
            "Develop FPGA applications.",
            "test"
        );

        assertFalse(service.isEligible(job));
    }

    @Test
    void acceptsJuniorDeveloper() {
        Job job = new Job(
            "Junior Frontend utvecklare",
            "Example Company",
            "Stockholm, Sweden",
            JobType.FULL_TIME,
            "https://example.com/jobs/2",
            "JavaScript, TypeScript and React.",
            "test"
        );

        assertTrue(service.isEligible(job));
    }

    @Test
    void rejectsFiveYearRequirement() {
        Job job = new Job(
            "Software Developer",
            "Example Company",
            "Uppsala, Sweden",
            JobType.FULL_TIME,
            "https://example.com/jobs/3",
            "Requires 5 years of professional experience.",
            "test"
        );

        assertFalse(service.isEligible(job));
    }

    
@Test
void rejectsSeniorRoleHiddenInDescription() {
    Job job = new Job(
        "App Developer",
        "LumenRadio AB",
        "Göteborg, Sweden",
        JobType.FULL_TIME,
        "https://example.com/jobs/senior-app",
        "We are looking for our next Senior Mobile App Developer " +
            "to join our product development team.",
        "test"
    );

    assertFalse(service.isEligible(job));
}

@Test
void acceptsJobOpenToJuniorAndSeniorCandidates() {
    Job job = new Job(
        "Game Developer (backend)",
        "Hacksaw Studios AB",
        "Stockholm, Sweden",
        JobType.FULL_TIME,
        "https://example.com/jobs/game-backend",
        "We are looking for both junior and senior candidates. " +
            "You will work with back-end developers and designers.",
        "test"
    );

    assertTrue(service.isEligible(job));
}


@Test
void inactiveJobIsNotEligible() {
    Job job = new Job(
        "Junior Java Developer",
        "Example Norway AS",
        "Oslo, Norway",
        JobType.FULL_TIME,
        "https://example.com/jobs/123",
        "Entry-level Java developer position.",
        "NAV"
    );

    job.setActive(false);

    assertFalse(service.isEligible(job));
}



}
