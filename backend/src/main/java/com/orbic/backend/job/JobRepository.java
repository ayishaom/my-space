package com.orbic.backend.job;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.List;
import org.springframework.data.domain.Pageable;

public interface JobRepository extends JpaRepository<Job, Long> {
    boolean existsByUrl(String url);

    Optional<Job> findByUrl(String url);

    Optional<Job> findBySourceAndExternalId(
        String source,
        String externalId
    );
    
    List<Job> findBySourceAndActiveTrueAndIdGreaterThanOrderByIdAsc(
        String source,
        Long id,
        Pageable pageable
    );

}
