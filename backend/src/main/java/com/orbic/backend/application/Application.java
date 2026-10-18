package com.orbic.backend.application;


import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.Id;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;


import jakarta.persistence.Column;
import jakarta.persistence.Enumerated;
import jakarta.persistence.EnumType;

import com.orbic.backend.job.Job;
import jakarta.persistence.OneToOne;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.FetchType;
import com.orbic.backend.auth.User;
import com.fasterxml.jackson.annotation.JsonIgnore;

import java.time.Instant;

@Entity
@Table(name = "applications")
public class Application {
@Id 
@GeneratedValue(strategy = GenerationType.IDENTITY)
private Long id;

@ManyToOne(fetch = FetchType.LAZY)
@JoinColumn(name = "job_id", nullable = false)
private Job job;

@ManyToOne(fetch = FetchType.LAZY, optional = false)
@JoinColumn(name = "user_id", nullable = false)
private User user;

@Enumerated(EnumType.STRING)
@Column(name = "status", nullable = false, length = 50)
private ApplicationStatus status;

@Column(name = "applied_at")
private Instant appliedAt;


@Column(name = "notes")
private String notes;

public  Application() {

}

public Application(
    Job job, 
    ApplicationStatus status,
    Instant appliedAt,
    String notes) {

        this.job = job;
        this.status = status;
        this.appliedAt = appliedAt;
        this.notes = notes;

    }

    public Long getId(){
        return id;
    }

    public Job getJob(){
        return job;
    }

    public ApplicationStatus getStatus(){
        return status;
    }

    public Instant getAppliedAt(){
        return appliedAt;
    }

    public String getNotes(){
        return notes;
    }

    public void setStatus(ApplicationStatus status) {
    this.status = status;
}

    public void setAppliedAt(Instant appliedAt) {
    this.appliedAt = appliedAt;
}

    public void setNotes(String notes) {
    this.notes = notes;
}  
    @JsonIgnore
    public User getUser() {
        return user;
}

    public void setUser(User user) {
        this.user = user;
}



}

