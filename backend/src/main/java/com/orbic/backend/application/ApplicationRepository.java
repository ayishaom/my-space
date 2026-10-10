package com.orbic.backend.application;


import org.springframework.data.jpa.repository.JpaRepository;
public interface ApplicationRepository extends JpaRepository<Application , Long> {
    boolean existsByJob_Id(Long jobId);
}
