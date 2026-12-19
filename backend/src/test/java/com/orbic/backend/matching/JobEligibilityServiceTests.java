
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

    @Test
    void acceptsJuniorSystemutvecklare() {
        assertTrue(service.isEligible(
            createJob("Junior Systemutvecklare", "Stockholm, Sweden")
        ));
    }

    @Test
    void acceptsJuniorJavautvecklare() {
        assertTrue(service.isEligible(
            createJob("Junior Javautvecklare", "Solna, Sweden")
        ));
    }

    @Test
    void acceptsJuniorMjukvaruutvecklare() {
        assertTrue(service.isEligible(
            createJob("Junior Mjukvaruutvecklare", "Malmo, Sweden")
        ));
    }

    @Test
    void acceptsJuniorBackendutvikler() {
        assertTrue(service.isEligible(
            createJob("Junior Backendutvikler", "Oslo, Norway")
        ));
    }

    @Test
    void rejectsSeniorSystemutvecklare() {
        assertFalse(service.isEligible(
            createJob("Senior Systemutvecklare", "Stockholm, Sweden")
        ));
    }

    @Test
    void rejectsNullJob() {
        assertFalse(service.isEligible(null));
    }

    private Job createJob(String title, String location) {
        return new Job(
            title,
            "Example Company",
            location,
            JobType.FULL_TIME,
            "https://example.com/jobs/regression",
            "Software development using Java and modern technologies.",
            "test"
        );
    }


    @Test
    void acceptsCompanyHistory() {
        assertTrue(service.isEligible(
            createDescriptionJob(
                "Our company was founded 10 years ago."
            )
        ));
    }

    @Test
    void acceptsSeniorColleagues() {
        assertTrue(service.isEligible(
            createDescriptionJob(
                "You will work alongside senior developers."
            )
        ));
    }

    @Test
    void acceptsSeniorMentorship() {
        assertTrue(service.isEligible(
            createDescriptionJob(
                "You will be mentored by a senior engineer."
            )
        ));
    }

    @Test
    void acceptsNoExperienceRequirement() {
        assertTrue(service.isEligible(
            createDescriptionJob(
                "No previous experience required."
            )
        ));
    }

    @Test
    void rejectsExplicitSeniorHiring() {
        assertFalse(service.isEligible(
            createDescriptionJob(
                "We are hiring a Senior Java Developer."
            )
        ));
    }

    @Test
    void rejectsSwedishExperienceRequirement() {
        assertFalse(service.isEligible(
            createDescriptionJob(
                "Minst 5 \u00e5rs erfarenhet av systemutveckling."
            )
        ));
    }

    private Job createDescriptionJob(String description) {
        return new Job(
            "Software Developer",
            "Example Company",
            "Stockholm, Sweden",
            JobType.FULL_TIME,
            "https://example.com/jobs/experience-test",
            description,
            "test"
        );
    }

    @Test
    void rejectsExpiredDeadline() {
        Job job = createDescriptionJob("Java development.");
        job.setApplicationDeadline(stockholmToday().minusDays(1));

        assertFalse(service.isEligible(job));
    }

    @Test
    void acceptsDeadlineToday() {
        Job job = createDescriptionJob("Java development.");
        job.setApplicationDeadline(stockholmToday());

        assertTrue(service.isEligible(job));
    }

    @Test
    void acceptsDeadlineTomorrow() {
        Job job = createDescriptionJob("Java development.");
        job.setApplicationDeadline(stockholmToday().plusDays(1));

        assertTrue(service.isEligible(job));
    }

    @Test
    void acceptsUnknownDeadline() {
        Job job = createDescriptionJob("Java development.");
        job.setApplicationDeadline(null);

        assertTrue(service.isEligible(job));
    }

    @Test
    void rejectsInactiveJobWithFutureDeadline() {
        Job job = createDescriptionJob("Java development.");
        job.setApplicationDeadline(stockholmToday().plusDays(30));
        job.setActive(false);

        assertFalse(service.isEligible(job));
    }

    private java.time.LocalDate stockholmToday() {
        return java.time.LocalDate.now(
            java.time.ZoneId.of("Europe/Stockholm")
        );
    }
}
