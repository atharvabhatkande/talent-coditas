package com.talenta.job.controller;

import com.talenta.job.dto.request.JobRequest;
import com.talenta.job.dto.response.*;
import com.talenta.job.exception.ForbiddenException;
import com.talenta.job.service.JobService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/jobs")
public class JobController {

    private final JobService jobService;

    @PostMapping
    public ResponseEntity<ApplicationResponse<JobResponse>> createJob(
            @RequestHeader("X-User-Id") UUID userId,
            @RequestHeader("X-Role") String role,
            @Valid @RequestBody JobRequest request) {
        validateRole(role, "RECRUITER");
        ApplicationResponse<JobResponse> response = new ApplicationResponse<>(
                jobService.create(userId, request));
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<ApplicationResponse<PageResponse<JobResponse>>> listOpenJobs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        ApplicationResponse<PageResponse<JobResponse>> response = new ApplicationResponse<>(
                jobService.list(page, size));
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApplicationResponse<JobResponse>> getJobById(
            @PathVariable UUID id) {
        ApplicationResponse<JobResponse> response = new ApplicationResponse<>(
                jobService.getById(id));
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{id}/close")
    public ResponseEntity<ApplicationResponse<SingleResponse>> closeJob(
            @RequestHeader("X-User-Id") UUID userId,
            @RequestHeader("X-Role") String role,
            @PathVariable UUID id) {
        validateRole(role, "RECRUITER");
        ApplicationResponse<SingleResponse> response = new ApplicationResponse<>(
                jobService.closeJob(id, userId));
        return ResponseEntity.ok(response);
    }

    @GetMapping("/my")
    public ResponseEntity<ApplicationResponse<PageResponse<JobResponse>>> getMyJobs(
            @RequestHeader("X-User-Id") UUID userId,
            @RequestHeader("X-Role") String role,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        validateRole(role, "RECRUITER");
        ApplicationResponse<PageResponse<JobResponse>> response = new ApplicationResponse<>(
                jobService.getByRecruiter(userId, page, size));
        return ResponseEntity.ok(response);
    }

    private void validateRole(String actual, String expected) {
        if (!expected.equals(actual)) {
            throw new ForbiddenException(expected + " only");
        }
    }
}
