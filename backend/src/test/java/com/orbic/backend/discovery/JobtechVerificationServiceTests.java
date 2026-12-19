package com.orbic.backend.discovery;

import com.orbic.backend.job.Job;
import com.orbic.backend.job.JobRepository;
import com.orbic.backend.job.JobType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class JobtechVerificationServiceTests {

    private static final String SOURCE =
        "Arbetsf\u00f6rmedlingen";

    private static final String ID = "31385450";

    private JobtechClient client;
    private JobRepository repository;
    private JobtechVerificationService service;
    private Job job;

    @BeforeEach
    void setUp() {
        client = mock(JobtechClient.class);
        repository = mock(JobRepository.class);

        service = new JobtechVerificationService(
            client, repository
        );

        job = new Job(
            "Junior Java Developer",
            "Example Company",
            "Stockholm, Sweden",
            JobType.FULL_TIME,
            "https://arbetsformedlingen.se/platsbanken/annonser/" + ID,
            "Java development",
            SOURCE
        );

        ReflectionTestUtils.setField(job, "id", 42L);

        when(repository
            .findBySourceAndActiveTrueAndIdGreaterThanOrderByIdAsc(
                SOURCE, 0L, PageRequest.of(0, 20)
            ))
            .thenReturn(List.of(job));

        when(repository.findBySourceAndExternalId(SOURCE, ID))
            .thenReturn(Optional.empty());
    }

    @Test
    void deactivatesUnavailableVacancy() {
        when(client.fetchById(ID))
            .thenThrow(new HttpClientErrorException(
                HttpStatus.NOT_FOUND
            ));

        service.verifyJobs();

        assertFalse(job.isActive());
        assertEquals(ID, job.getExternalId());
        assertEquals(Long.valueOf(42L), job.getId());

        verify(repository).save(job);
    }

    @Test
    void deactivatesRemovedVacancy() {
        when(client.fetchById(ID))
            .thenReturn(new ObjectMapper().readTree("""
                {
                    "id": "31385450",
                    "removed": true
                }
                """));

        service.verifyJobs();

        assertFalse(job.isActive());
        verify(repository).save(job);
    }

    @Test
    void refreshesAvailableVacancy() {
        when(client.fetchById(ID))
            .thenReturn(new ObjectMapper().readTree("""
                {
                    "id": "31385450",
                    "removed": false,
                    "application_deadline": "2099-12-31T23:59:59"
                }
                """));

        service.verifyJobs();

        assertTrue(job.isActive());
        assertEquals(ID, job.getExternalId());
        assertEquals(
            LocalDate.of(2099, 12, 31),
            job.getApplicationDeadline()
        );

        verify(repository).save(job);
    }

    @Test
    void preservesVacancyWhenRateLimited() {
        when(client.fetchById(ID))
            .thenThrow(new HttpClientErrorException(
                HttpStatus.TOO_MANY_REQUESTS
            ));

        service.verifyJobs();

        assertTrue(job.isActive());
        assertNull(job.getExternalId());
        verify(repository, never()).save(any(Job.class));
    }

    @Test
    void preservesVacancyOnServerFailure() {
        when(client.fetchById(ID))
            .thenThrow(new HttpServerErrorException(
                HttpStatus.INTERNAL_SERVER_ERROR
            ));

        service.verifyJobs();

        assertTrue(job.isActive());
        verify(repository, never()).save(any(Job.class));
    }

    @Test
    void preservesVacancyOnConnectionFailure() {
        when(client.fetchById(ID))
            .thenThrow(new ResourceAccessException(
                "Connection timed out"
            ));

        service.verifyJobs();

        assertTrue(job.isActive());
        verify(repository, never()).save(any(Job.class));
    }

    @Test
    void rejectsMismatchedResponseId() {
        when(client.fetchById(ID))
            .thenReturn(new ObjectMapper().readTree("""
                {
                    "id": "99999999",
                    "removed": true
                }
                """));

        service.verifyJobs();

        assertTrue(job.isActive());
        assertNull(job.getExternalId());
        verify(repository, never()).save(any(Job.class));
    }

    @Test
    void rejectsConflictingStoredId() {
        job.setExternalId("99999999");

        service.verifyJobs();

        assertTrue(job.isActive());
        verifyNoInteractions(client);
        verify(repository, never()).save(any(Job.class));
    }

    @Test
    void advancesVerificationCursor() {
        when(client.fetchById(ID))
            .thenReturn(new ObjectMapper().readTree("""
                {
                    "id": "31385450",
                    "removed": false
                }
                """));

        service.verifyJobs();
        service.verifyJobs();

        verify(repository)
            .findBySourceAndActiveTrueAndIdGreaterThanOrderByIdAsc(
                SOURCE, 42L, PageRequest.of(0, 20)
            );
    }

    @Test
    void retriesFailedVacancy() {
        when(client.fetchById(ID))
            .thenThrow(new ResourceAccessException("Timeout"))
            .thenReturn(new ObjectMapper().readTree("""
                {
                    "id": "31385450",
                    "removed": false
                }
                """));

        service.verifyJobs();
        service.verifyJobs();

        verify(client, times(2)).fetchById(ID);
        verify(repository, times(1)).save(job);
        assertTrue(job.isActive());
    }

    @Test
    void skipsDuplicateProviderId() {
        Job other = new Job(
            "Another Developer",
            "Example Company",
            "Stockholm, Sweden",
            JobType.FULL_TIME,
            "https://example.com/another-job",
            "Development",
            SOURCE
        );

        ReflectionTestUtils.setField(other, "id", 43L);
        other.setExternalId(ID);

        when(repository.findBySourceAndExternalId(SOURCE, ID))
            .thenReturn(Optional.of(other));

        service.verifyJobs();

        assertTrue(job.isActive());
        assertNull(job.getExternalId());
        verifyNoInteractions(client);
        verify(repository, never()).save(any(Job.class));
    }

    @Test
    void rejectsMissingRemovedFlag() {
        when(client.fetchById(ID))
            .thenReturn(new ObjectMapper().readTree("""
                {
                    "id": "31385450"
                }
                """));

        service.verifyJobs();

        assertTrue(job.isActive());
        assertNull(job.getExternalId());
        verify(repository, never()).save(any(Job.class));
    }

    @Test
    void preservesExistingDeadlineWhenInvalid() {
        LocalDate original = LocalDate.of(2099, 6, 30);
        job.setApplicationDeadline(original);

        when(client.fetchById(ID))
            .thenReturn(new ObjectMapper().readTree("""
                {
                    "id": "31385450",
                    "removed": false,
                    "application_deadline": "invalid-date"
                }
                """));

        service.verifyJobs();

        assertTrue(job.isActive());
        assertEquals(original, job.getApplicationDeadline());
        verify(repository).save(job);
    }

    @Test
    void wrapsCursorAtEndOfCycle() {
        when(client.fetchById(ID))
            .thenReturn(new ObjectMapper().readTree("""
                {
                    "id": "31385450",
                    "removed": false
                }
                """));

        when(repository
            .findBySourceAndActiveTrueAndIdGreaterThanOrderByIdAsc(
                SOURCE, 42L, PageRequest.of(0, 20)
            ))
            .thenReturn(List.of());

        service.verifyJobs();
        service.verifyJobs();

        verify(repository, times(2))
            .findBySourceAndActiveTrueAndIdGreaterThanOrderByIdAsc(
                SOURCE, 0L, PageRequest.of(0, 20)
            );

        verify(client, times(2)).fetchById(ID);
    }
}
