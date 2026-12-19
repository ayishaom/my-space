package com.orbic.backend.discovery;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JobtechListingIdTests {

    @Test
    void extractsLegacyListingId() {
        assertEquals(
            "31385450",
            JobtechListingId.fromUrl(
                "https://arbetsformedlingen.se/platsbanken/annonser/31385450"
            ).orElseThrow()
        );
    }

    @Test
    void acceptsSurroundingWhitespace() {
        assertEquals(
            "31642824",
            JobtechListingId.fromUrl(
                "  https://arbetsformedlingen.se/platsbanken/annonser/31642824  "
            ).orElseThrow()
        );
    }

    @Test
    void rejectsUnrelatedDomain() {
        assertTrue(JobtechListingId.fromUrl(
            "https://example.com/platsbanken/annonser/31385450"
        ).isEmpty());
    }

    @Test
    void rejectsDeceptiveDomain() {
        assertTrue(JobtechListingId.fromUrl(
            "https://arbetsformedlingen.se.example.com/platsbanken/annonser/31385450"
        ).isEmpty());
    }

    @Test
    void rejectsNonNumericId() {
        assertTrue(JobtechListingId.fromUrl(
            "https://arbetsformedlingen.se/platsbanken/annonser/abc"
        ).isEmpty());
    }

    @Test
    void rejectsMissingId() {
        assertTrue(JobtechListingId.fromUrl(
            "https://arbetsformedlingen.se/platsbanken/annonser/"
        ).isEmpty());
    }

    @Test
    void rejectsNullUrl() {
        assertTrue(JobtechListingId.fromUrl(null).isEmpty());
    }

    @Test
    void rejectsBlankUrl() {
        assertTrue(JobtechListingId.fromUrl("   ").isEmpty());
    }
}
