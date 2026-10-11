package com.orbic.backend.application;
import com.orbic.backend.job.JobRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;
import java.time.Instant;

import com.orbic.backend.job.Job;

@Service
public class ApplicationService {
    private final ApplicationRepository applicationRepository;
    private final JobRepository jobRepository;

    public ApplicationService(
         ApplicationRepository applicationRepository,
         JobRepository jobRepository){
        this.applicationRepository = applicationRepository;
        this.jobRepository = jobRepository;
    }

    public List <Application> getAllApplications(){
        return applicationRepository.findAll();
    }

    public Optional <Application> getApplicationById(Long id){
        return applicationRepository.findById(id);

    }

    public Application createApplication(CreateApplicationRequest request){
        Job job = jobRepository.findById(request.jobId())
    .orElseThrow(() -> new ResponseStatusException(
        HttpStatus.NOT_FOUND, "Job not found"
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
        return applicationRepository.save(application);
    }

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

    return applicationRepository.save(application);
}
    
}
