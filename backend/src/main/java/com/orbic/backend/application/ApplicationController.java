package com.orbic.backend.application;

import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import org.springframework.web.bind.annotation.RequestBody;

import jakarta.validation.Valid;

import java.util.List;

@RestController
@RequestMapping("/api/applications")
public class ApplicationController {
    
    private final ApplicationService applicationService;
    public ApplicationController(ApplicationService applicationService){
        this.applicationService = applicationService;
    }

 @GetMapping
 public List<Application>getAllApplications(){
    return applicationService.getAllApplications();
 }

 @PostMapping
 public Application createApplication(@Valid @RequestBody CreateApplicationRequest request){
    return applicationService.createApplication(request);
 }

@GetMapping("/{id}")
public ResponseEntity<Application>getApplicationById(@PathVariable Long id){
    return ResponseEntity.of(applicationService.getApplicationById(id));
}

@PatchMapping("/{id}")
public Application updateApplication(
    @PathVariable Long id,
    @Valid @RequestBody UpdateApplicationRequest request
) {
    return applicationService.updateApplication(id, request);
}






}
