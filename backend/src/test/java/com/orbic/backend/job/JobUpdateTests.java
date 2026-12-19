package com.orbic.backend.job;

import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Instant;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class JobUpdateTests {

    private Job createJob(String source, String externalId) {
        Job job = new Job(
            "Junior Java Developer",
            "Example Company",
            "Stockholm, Sweden",
            JobType.FULL_TIME,
            "https://example.com/jobs/123",
            "Original job description.",
            source
        );

        job.setExternalId(externalId);
        return job;
    }

    @Test
    void refreshesJobInformation() {
        Job existing = createJob("JobTech", "123");

        Job incoming = new Job(
            "Junior Backend Developer",
            "Updated Company",
            "Solna, Sweden",
            JobType.INTERNSHIP,
            "https://example.com/jobs/updated",
            "Updated job description.",
            "JobTech"
        );

        incoming.setExternalId("123");
        incoming.setApplicationDeadline(
            LocalDate.of(2027, 1, 31)
        );
        incoming.setActive(false);

        existing.updateFrom(incoming);

        assertEquals(incoming.getTitle(), existing.getTitle());
        assertEquals(incoming.getCompany(), existing.getCompany());
        assertEquals(incoming.getLocation(), existing.getLocation());
        assertEquals(incoming.getType(), existing.getType());
        assertEquals(incoming.getUrl(), existing.getUrl());
        assertEquals(incoming.getDescription(), existing.getDescription());
        assertEquals(
            incoming.getApplicationDeadline(),
            existing.getApplicationDeadline()
        );
        assertFalse(existing.isActive());
    }

    @Test
    void preservesDatabaseIdentity() {
        Job existing = createJob("JobTech", "123");

        Instant discoveredAt =
            Instant.parse("2026-10-01T10:00:00Z");

        ReflectionTestUtils.setField(existing, "id", 42L);
        ReflectionTestUtils.setField(
            existing, "discoveredAt", discoveredAt
        );

        existing.updateFrom(createJob("JobTech", "123"));

        assertEquals(Long.valueOf(42L), existing.getId());
        assertEquals(discoveredAt, existing.getDiscoveredAt());
        assertEquals("JobTech", existing.getSource());
    }

    @Test
    void assignsMissingExternalId() {
        Job existing = createJob("JobTech", null);

        existing.updateFrom(createJob("JobTech", "123"));

        assertEquals("123", existing.getExternalId());
    }

    @Test
    void preservesExistingExternalId() {
        Job existing = createJob("JobTech", "123");

        existing.updateFrom(createJob("JobTech", null));

        assertEquals("123", existing.getExternalId());
    }

    @Test
    void rejectsDifferentSource() {
        Job existing = createJob("JobTech", "123");

        assertThrows(
            IllegalArgumentException.class,
            () -> existing.updateFrom(
                createJob("Remotive", "123")
            )
        );
    }

    @Test
    void rejectsConflictingExternalId() {
        Job existing = createJob("JobTech", "123");

        assertThrows(
            IllegalArgumentException.class,
            () -> existing.updateFrom(
                createJob("JobTech", "456")
            )
        );

        assertEquals("123", existing.getExternalId());
    }

    @Test
    void rejectsNullIncomingJob() {
        Job existing = createJob("JobTech", "123");

        assertThrows(
            IllegalArgumentException.class,
            () -> existing.updateFrom(null)
        );
    }
}
