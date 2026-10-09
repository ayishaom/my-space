package com.orbic.backend.job;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import org.springframework.web.bind.annotation.GetMapping;
import java.util.List;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import org.springframework.web.bind.annotation.PathVariable;

import org.springframework.http.ResponseEntity;


@RestController
@RequestMapping ("/api/jobs")
public class JobController {

    private final JobService jobService;
    public JobController(JobService jobService) {
    this.jobService = jobService;
}

@GetMapping
public List<Job> getAllJobs(){
    return jobService.getAllJobs();
}

@PostMapping 
public Job createJob(@RequestBody Job job) {
    return jobService.createJob(job);
}

@GetMapping("/{id}")
public ResponseEntity<Job> getJobById(@PathVariable Long id){
    return ResponseEntity.of(jobService.getJobById(id));
}

}