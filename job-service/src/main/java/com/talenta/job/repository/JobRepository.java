package com.talenta.job.repository;

import com.talenta.job.entity.Job;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface JobRepository extends JpaRepository<Job, UUID> {

    Page<Job> findByOpenTrueOrderByCreatedAtDesc(Pageable pageable);

    Page<Job> findByCreatedByOrderByCreatedAtDesc(UUID createdBy, Pageable pageable);
}
