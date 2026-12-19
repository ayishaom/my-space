package com.orbic.backend.discovery;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class JobtechDeadlineParsingTests {

    @Test
    void parsesDateOnlyDeadline() {
        assertEquals(
            LocalDate.of(2026, 12, 24),
            JobtechImportService.parseApplicationDeadline(
                "2026-12-24"
            )
        );
    }

    @Test
    void parsesJobtechTimestamp() {
        assertEquals(
            LocalDate.of(2026, 12, 24),
            JobtechImportService.parseApplicationDeadline(
                "2026-12-24T23:59:59"
            )
        );
    }

    @Test
    void parsesTimestampWithOffset() {
        assertEquals(
            LocalDate.of(2026, 12, 24),
            JobtechImportService.parseApplicationDeadline(
                "2026-12-24T23:59:59+01:00"
            )
        );
    }

    @Test
    void handlesBlankDeadline() {
        assertNull(
            JobtechImportService.parseApplicationDeadline("")
        );

        assertNull(
            JobtechImportService.parseApplicationDeadline("   ")
        );
    }

    @Test
    void handlesNullDeadline() {
        assertNull(
            JobtechImportService.parseApplicationDeadline(null)
        );
    }

    @Test
    void handlesInvalidDeadline() {
        assertNull(
            JobtechImportService.parseApplicationDeadline(
                "not-a-date"
            )
        );

        assertNull(
            JobtechImportService.parseApplicationDeadline(
                "2026-02-30"
            )
        );
    }
}