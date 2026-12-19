package com.orbic.backend.discovery;

import com.orbic.backend.job.Job;
import com.orbic.backend.job.JobRepository;
import com.orbic.backend.job.JobType;
import com.orbic.backend.job.JobDetailsService;
import com.orbic.backend.matching.JobEligibilityService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.test.util.ReflectionTestUtils;

import tools.jackson.databind.ObjectMapper;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

class JobtechImportServiceTests {

    private static final String SOURCE = "Arbetsf\u00f6rmedlingen";
    private static final String URL = "https://example.com/jobs/123";

    private JobtechClient client;
    private JobRepository repository;
    private JobEligibilityService eligibilityService;
    private JobtechImportService service;
    private JobtechVerificationService verificationService;

    @BeforeEach
    void setUp() {
        client = mock(JobtechClient.class);
        repository = mock(JobRepository.class);
        eligibilityService = mock(JobEligibilityService.class);

        JobDetailsService detailsService =
            mock(JobDetailsService.class);

        verificationService = mock(JobtechVerificationService.class);
        service = new JobtechImportService(client, repository, eligibilityService, detailsService, verificationService);

        ObjectMapper mapper = new ObjectMapper();

        when(client.search(anyString(), anyInt()))
            .thenReturn(mapper.readTree("""
                {"hits":[]}
                """));

        when(client.search("junior utvecklare", 40))
            .thenReturn(mapper.readTree("""
                {
                    "hits": [
                        {
                            "id": "123",
                            "headline": "Junior Java Developer",
                            "employer": {
                                "name": "Example Company"
                            },
                            "description": {
                                "text": "Updated description"
                            },
                            "workplace_address": {
                                "municipality": "Stockholm"
                            },
                            "webpage_url": "https://example.com/jobs/123",
                            "application_deadline": "2099-12-31T23:59:59"
                        }
                    ]
                }
                """));

        when(eligibilityService.isEligible(any(Job.class)))
            .thenReturn(true);

        when(repository.findBySourceAndExternalId(
            anyString(), anyString()
        )).thenReturn(Optional.empty());

        when(repository.findByUrl(anyString()))
            .thenReturn(Optional.empty());
    }

    private Job existingJob(
        String source,
        String externalId,
        Long databaseId
    ) {
        Job job = new Job(
            "Original title",
            "Original company",
            "Stockholm, Sweden",
            JobType.FULL_TIME,
            URL,
            "Original description",
            source
        );

        job.setExternalId(externalId);

        ReflectionTestUtils.setField(
            job, "id", databaseId
        );

        return job;
    }

    @Test
    void insertsNewListing() {
        assertEquals(1, service.importJobs());

        ArgumentCaptor<Job> captor =
            ArgumentCaptor.forClass(Job.class);

        verify(repository).save(captor.capture());

        Job saved = captor.getValue();

        assertEquals("123", saved.getExternalId());
        assertEquals(SOURCE, saved.getSource());
        assertEquals("Junior Java Developer", saved.getTitle());
        assertEquals(URL, saved.getUrl());
    }

    @Test
    void refreshesExistingProviderId() {
        Job existing = existingJob(SOURCE, "123", 42L);

        when(repository.findBySourceAndExternalId(
            SOURCE, "123"
        )).thenReturn(Optional.of(existing));

        assertEquals(0, service.importJobs());

        verify(repository).save(same(existing));

        assertEquals(Long.valueOf(42L), existing.getId());
        assertEquals("Junior Java Developer", existing.getTitle());
        assertEquals("Updated description", existing.getDescription());
    }

    @Test
    void refreshesLegacyUrlAndAssignsExternalId() {
        Job existing = existingJob(SOURCE, null, 42L);

        when(repository.findByUrl(URL))
            .thenReturn(Optional.of(existing));

        assertEquals(0, service.importJobs());

        verify(repository).save(same(existing));

        assertEquals("123", existing.getExternalId());
        assertEquals(Long.valueOf(42L), existing.getId());
    }

    @Test
    void skipsDifferentProvider() {
        Job existing = existingJob("Remotive", null, 42L);

        when(repository.findByUrl(URL))
            .thenReturn(Optional.of(existing));

        assertEquals(0, service.importJobs());

        verify(repository, never()).save(any(Job.class));

        assertEquals("Original title", existing.getTitle());
    }

    @Test
    void skipsConflictingExternalId() {
        Job existing = existingJob(SOURCE, "456", 42L);

        when(repository.findByUrl(URL))
            .thenReturn(Optional.of(existing));

        assertEquals(0, service.importJobs());

        verify(repository, never()).save(any(Job.class));

        assertEquals("456", existing.getExternalId());
    }

    @Test
    void skipsConflictingDatabaseRecords() {
        Job byId = existingJob(SOURCE, "123", 42L);
        Job byUrl = existingJob(SOURCE, null, 43L);

        when(repository.findBySourceAndExternalId(
            SOURCE, "123"
        )).thenReturn(Optional.of(byId));

        when(repository.findByUrl(URL))
            .thenReturn(Optional.of(byUrl));

        assertEquals(0, service.importJobs());

        verify(repository, never()).save(any(Job.class));

        assertEquals("Original title", byId.getTitle());
        assertEquals("Original title", byUrl.getTitle());
    }

    @Test
    void skipsIneligibleListing() {
        when(eligibilityService.isEligible(any(Job.class)))
            .thenReturn(false);

        assertEquals(0, service.importJobs());

        verify(repository, never()).save(any(Job.class));
    }

    @Test
    void processesRepeatedListingOnlyOnce() {
        var response = client.search("junior utvecklare", 40);

        when(client.search("praktik", 40))
            .thenReturn(response);

        assertEquals(1, service.importJobs());

        verify(repository, times(1))
            .save(any(Job.class));

        verify(eligibilityService, times(1))
            .isEligible(any(Job.class));
    }

    @Test
    void refreshesExistingIneligibleListing() {
        Job existing = existingJob(SOURCE, "123", 42L);

        when(repository.findBySourceAndExternalId(SOURCE, "123"))
            .thenReturn(Optional.of(existing));

        when(eligibilityService.isEligible(any(Job.class)))
            .thenReturn(false);

        assertEquals(0, service.importJobs());

        verify(repository).save(same(existing));
        assertEquals("Junior Java Developer", existing.getTitle());
        assertEquals(Long.valueOf(42L), existing.getId());
    }

    @Test
    void deactivatesExplicitlyRemovedExistingListing() {
        Job existing = existingJob(SOURCE, "123", 42L);

        when(repository.findBySourceAndExternalId(SOURCE, "123"))
            .thenReturn(Optional.of(existing));

        when(client.search("junior utvecklare", 40))
            .thenReturn(new ObjectMapper().readTree("""
                {
                    "hits": [
                        {
                            "id": "123",
                            "headline": "Junior Java Developer",
                            "employer": {
                                "name": "Example Company"
                            },
                            "webpage_url": "https://example.com/jobs/123",
                            "removed": true
                        }
                    ]
                }
                """));

        when(eligibilityService.isEligible(any(Job.class)))
            .thenAnswer(invocation ->
                ((Job) invocation.getArgument(0)).isActive()
            );

        assertEquals(0, service.importJobs());
        assertFalse(existing.isActive());

        verify(repository).save(same(existing));
    }

    @Test
    void skipsNewExplicitlyRemovedListing() {
        when(client.search("junior utvecklare", 40))
            .thenReturn(new ObjectMapper().readTree("""
                {
                    "hits": [
                        {
                            "id": "123",
                            "headline": "Junior Java Developer",
                            "employer": {
                                "name": "Example Company"
                            },
                            "webpage_url": "https://example.com/jobs/123",
                            "removed": true
                        }
                    ]
                }
                """));

        when(eligibilityService.isEligible(any(Job.class)))
            .thenAnswer(invocation ->
                ((Job) invocation.getArgument(0)).isActive()
            );

        assertEquals(0, service.importJobs());

        verify(repository, never()).save(any(Job.class));
    }

    @Test
    void invokesVerificationAfterSuccessfulImport() {
        service.importJobs();

        var order = inOrder(repository, verificationService);

        order.verify(repository).save(any(Job.class));
        order.verify(verificationService).verifyJobs();
    }
}
