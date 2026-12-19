
package com.orbic.backend.job;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.Id;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Column;
import jakarta.persistence.Enumerated;
import jakarta.persistence.EnumType;

import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "jobs")
public class Job {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "title", nullable = false, length = 255)
    private String title;

    @Column(name = "company", nullable = false, length = 255)
    private String company;

    @Column(name = "location", nullable = false, length = 255)
    private String location;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, length = 50)
    private JobType type;

    @Column(name = "url", nullable = false, length = 2048, unique = true)
    private String url;

    @Column(name = "description")
    private String description;

    @Column(name = "source", nullable = false, length = 100)
    private String source;

    @Column(
        name = "discovered_at",
        nullable = false,
        insertable = false,
        updatable = false
    )
    private Instant discoveredAt;

    @Column(name = "application_deadline")
    private LocalDate applicationDeadline;

    @Enumerated(EnumType.STRING)
    @Column(name = "work_arrangement", length = 20)
    private WorkArrangement workArrangement;

    @Enumerated(EnumType.STRING)
    @Column(name = "experience_level", length = 20)
    private ExperienceLevel experienceLevel;

    @Column(nullable = false)
    private boolean active = true;

    @Column(name = "external_id", length = 255)
    private String externalId;

    // Required by JPA
    public Job() {
    }

    // Existing constructor used by the importers and tests
    public Job(
        String title,
        String company,
        String location,
        JobType type,
        String url,
        String description,
        String source
    ) {
        this.title = title;
        this.company = company;
        this.location = location;
        this.type = type;
        this.url = url;
        this.description = description;
        this.source = source;
    }

    // Getters

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getCompany() {
        return company;
    }

    public String getLocation() {
        return location;
    }

    public JobType getType() {
        return type;
    }

    public String getUrl() {
        return url;
    }

    public String getDescription() {
        return description;
    }

    public String getSource() {
        return source;
    }

    public Instant getDiscoveredAt() {
        return discoveredAt;
    }

    public LocalDate getApplicationDeadline() {
        return applicationDeadline;
    }

    public WorkArrangement getWorkArrangement() {
        return workArrangement;
    }

    public ExperienceLevel getExperienceLevel() {
        return experienceLevel;
    }

    public boolean isActive(){
      return active;
    }

    public void setActive(boolean active){
      this.active = active;
    }

    public String getExternalId(){
      return externalId;
    }

    public void setExternalId(String externalId){
      this.externalId = externalId;
    }

    // Setters for the new job details

    public void setApplicationDeadline(
        LocalDate applicationDeadline
    ) {
        this.applicationDeadline = applicationDeadline;
    }

    public void setWorkArrangement(
        WorkArrangement workArrangement
    ) {
        this.workArrangement = workArrangement;
    }

    public void setExperienceLevel(
        ExperienceLevel experienceLevel
    ) {
        this.experienceLevel = experienceLevel;
    }

    // Refresh imported information while preserving
    // the original database ID and discovery date.
    public void updateFrom(Job incoming) {
        if (incoming == null) {
            throw new IllegalArgumentException(
                "Incoming job must not be null."
            );
        }

        if (!java.util.Objects.equals(this.source, incoming.source)) {
            throw new IllegalArgumentException(
                "Cannot update a job from a different source."
            );
        }

        if (this.externalId != null
            && incoming.externalId != null
            && !this.externalId.equals(incoming.externalId)) {
            throw new IllegalArgumentException(
                "Cannot update a job with a different external ID."
            );
        }

        this.title = incoming.title;
        this.company = incoming.company;
        this.location = incoming.location;
        this.type = incoming.type;
        this.url = incoming.url;
        this.description = incoming.description;
        this.applicationDeadline = incoming.applicationDeadline;
        this.workArrangement = incoming.workArrangement;
        this.experienceLevel = incoming.experienceLevel;
        this.active = incoming.active;

        if (incoming.externalId != null) {
            this.externalId = incoming.externalId;
        }
    }

}
