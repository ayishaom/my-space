package com.orbic.backend.application;

import com.orbic.backend.automation.AutomationService;
import com.orbic.backend.job.Job;
import com.orbic.backend.job.JobRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Service
public class ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final JobRepository jobRepository;
    private final AutomationService automationService;

    public ApplicationService(
            ApplicationRepository applicationRepository,
            JobRepository jobRepository,
            AutomationService automationService
    ) {
        this.applicationRepository = applicationRepository;
        this.jobRepository = jobRepository;
        this.automationService = automationService;
    }

    @Transactional(readOnly = true)
    public List<Application> getAllApplications() {
        return applicationRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Optional<Application> getApplicationById(Long id) {
        return applicationRepository.findById(id);
    }

    @Transactional
    public Application createApplication(CreateApplicationRequest request) {
        Job job = jobRepository.findById(request.jobId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Job not found"
                ));

        if (applicationRepository.existsByJob_Id(request.jobId())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "An application already exists for this job"
            );
        }

        Application application = new Application(
                job,
                request.status(),
                null,
                request.notes()
        );

        Application savedApplication =
                applicationRepository.save(application);

        if (savedApplication.getStatus() == ApplicationStatus.APPLIED
                && savedApplication.getAppliedAt() == null) {
            savedApplication.setAppliedAt(Instant.now());
        }

        automationService.onApplicationCreated(savedApplication);

        return savedApplication;
    }

    @Transactional
    public Application updateApplication(
            Long id,
            UpdateApplicationRequest request
    ) {
        Application application = applicationRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Application not found"
                ));

        ApplicationStatus previousStatus = application.getStatus();
        ApplicationStatus newStatus = request.status();

        application.setStatus(newStatus);
        application.setNotes(request.notes());

        if (newStatus == ApplicationStatus.APPLIED
                && application.getAppliedAt() == null) {
            application.setAppliedAt(Instant.now());
        }

        Application savedApplication =
                applicationRepository.save(application);

        automationService.onApplicationStatusChanged(
                savedApplication,
                previousStatus
        );

        return savedApplication;
    }
}