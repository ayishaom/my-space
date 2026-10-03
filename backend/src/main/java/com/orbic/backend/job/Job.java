package com.orbic.backend.job;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.Id;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Column;
import java.time.Instant;
import jakarta.persistence.Enumerated;
import jakarta.persistence.EnumType;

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

    public Job(){
    }

    public Job(
         String title,
         String company,
         String location,
         JobType type,
         String url,
         String description,
         String source
    ){
        this.title = title;
        this.company = company;
        this.location = location;
        this.type = type;
        this.url = url;
        this.description = description;
        this.source = source;

        
   
    }

    public Long getId(){
     return id;
    }

    public String getTitle(){
     return title;
   }

   public String getCompany(){
     return company;
   }

   public String getLocation(){
     return location;
   }

   public JobType getType(){
     return type;
   }

   public String getUrl(){
     return url;
   }

   public String getDescription(){
     return description;
   }

   public String getSource(){
     return source;
   }

   public Instant getDiscoveredAt(){
     return discoveredAt;
   }

   
    



    
}


