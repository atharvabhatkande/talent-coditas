package com.talenta.job.service;

import com.talenta.job.dto.request.JobRequest;
import com.talenta.job.dto.response.InternalJobResponse;
import com.talenta.job.dto.response.JobResponse;
import com.talenta.job.dto.response.PageResponse;
import com.talenta.job.dto.response.SingleResponse;
import com.talenta.job.entity.Job;
import com.talenta.job.exception.ForbiddenException;
import com.talenta.job.exception.NotFoundException;
import com.talenta.job.mapper.JobMapper;
import com.talenta.job.repository.JobRepository;
import com.talenta.job.repository.RecruiterRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

import static com.talenta.job.constants.JobConstants.*;
import static com.talenta.job.constants.ExceptionConstants.NOT_FOUND;

@Service
@RequiredArgsConstructor
public class JobService {

    private final JobRepository jobRepository;
    private final RecruiterRepository recruiterRepository;
    private final JobMapper jobMapper;

    @Transactional
    public JobResponse create(UUID userId, JobRequest request) {
        recruiterRepository.findByUserId(userId)
                .orElseThrow(() -> new NotFoundException(CREATE_RECRUITER_FIRST));

        Job job = Job.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .requirements(request.getRequirements())
                .department(request.getDepartment())
                .experienceRequired(request.getExperienceRequired())
                .jobRole(request.getJobRole())
                .createdBy(userId)
                .open(true)
                .build();

        return jobMapper.toJobResponse(jobRepository.save(job));
    }

    public PageResponse<JobResponse> list(int page, int size) {
        Page<Job> jobs = jobRepository.findByOpenTrueOrderByCreatedAtDesc(PageRequest.of(page, size));
        List<JobResponse> jobResponses = jobs.stream().map(jobMapper::toJobResponse).toList();

        return new PageResponse<>(jobResponses, page, size, jobs.getTotalElements(), jobs.getTotalPages(), jobs.isLast());
    }

    public JobResponse getById(UUID id) {
        Job job = jobRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(JOB + NOT_FOUND));
        if (!job.isOpen()) {
            throw new NotFoundException(JOB + NOT_FOUND);
        }
        return jobMapper.toJobResponse(job);
    }

    @Transactional
    public SingleResponse closeJob(UUID id, UUID userId) {
        Job job = jobRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(JOB + NOT_FOUND));

        if (!job.getCreatedBy().equals(userId)) {
            throw new ForbiddenException(NOT_JOB_OWNER);
        }

        job.setOpen(false);
        jobRepository.save(job);

        return SingleResponse.builder()
                .message(JOB_CLOSED)
                .build();
    }

    public PageResponse<JobResponse> getByRecruiter(UUID userId, int page, int size) {
        Page<Job> jobs = jobRepository.findByCreatedByOrderByCreatedAtDesc(userId, PageRequest.of(page, size));
        List<JobResponse> jobResponses = jobs.stream().map(jobMapper::toJobResponse).toList();

        return new PageResponse<>(jobResponses, page, size, jobs.getTotalElements(), jobs.getTotalPages(), jobs.isLast());
    }

    public InternalJobResponse getInternalById(UUID id) {
        Job job = jobRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(JOB + NOT_FOUND));
        return jobMapper.toInternalJobResponse(job);
    }
}
