package com.orbic.backend.job;
import org.springframework.stereotype.Service;
import com.orbic.backend.matching.JobEligibilityService;
import java.util.List;
import java.util.Optional;

@Service 
public class JobService {
    private final JobRepository jobRepository;
    private final JobEligibilityService eligibilityService;

    public JobService(
        JobRepository jobRepository,
        JobEligibilityService eligibilityService){
        this.jobRepository = jobRepository;
        this.eligibilityService = eligibilityService;
    }

    public List <Job> getAllJobs(){
        return jobRepository.findAll()
        .stream()
        .filter(eligibilityService::isEligible)
        .toList();
    }

    public Optional<Job> getJobById(Long id) {
     return jobRepository.findById(id);
}

    public Job createJob(Job job) {
     return jobRepository.save(job);
}




}
