
package com.orbic.backend.application;

import com.orbic.backend.auth.CurrentUserService;
import com.orbic.backend.auth.User;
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
    private final CurrentUserService currentUserService;

    public ApplicationService(
            ApplicationRepository applicationRepository,
            JobRepository jobRepository,
            AutomationService automationService,
            CurrentUserService currentUserService
    ) {
        this.applicationRepository = applicationRepository;
        this.jobRepository = jobRepository;
        this.automationService = automationService;
        this.currentUserService = currentUserService;
    }

    @Transactional(readOnly = true)
    public List<Application> getAllApplications() {
        Long userId = currentUserService.requireCurrentUser().getId();

        return applicationRepository.findAllByUser_Id(userId);
    }

    @Transactional(readOnly = true)
    public Optional<Application> getApplicationById(Long id) {
        Long userId = currentUserService.requireCurrentUser().getId();

        return applicationRepository.findByIdAndUser_Id(id, userId);
    }

    @Transactional
    public Application createApplication(CreateApplicationRequest request) {
        User user = currentUserService.requireCurrentUser();

        Job job = jobRepository.findById(request.jobId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Job not found"
                ));

        if (applicationRepository.existsByJob_IdAndUser_Id(
                request.jobId(),
                user.getId()
        )) {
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

        // Every new application belongs to the logged-in user.
        application.setUser(user);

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
        Long userId = currentUserService.requireCurrentUser().getId();

        Application application =
                applicationRepository.findByIdAndUser_Id(id, userId)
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
