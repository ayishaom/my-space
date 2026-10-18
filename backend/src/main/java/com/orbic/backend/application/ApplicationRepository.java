
package com.orbic.backend.application;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ApplicationRepository extends JpaRepository<Application, Long> {

    List<Application> findAllByUser_Id(Long userId);

    Optional<Application> findByIdAndUser_Id(Long id, Long userId);

    boolean existsByJob_IdAndUser_Id(Long jobId, Long userId);



}
