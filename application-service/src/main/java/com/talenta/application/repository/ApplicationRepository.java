package com.talenta.application.repository;

import com.talenta.application.entity.Application;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ApplicationRepository extends JpaRepository<Application, UUID> {

    List<Application> findByCandidateIdOrderByCreatedAtDesc(UUID candidateId);

    List<Application> findByJobIdOrderByCreatedAtDesc(UUID jobId);

    List<Application> findAllByOrderByCreatedAtDesc();

    boolean existsByCandidateIdAndJobId(UUID candidateId, UUID jobId);
}
