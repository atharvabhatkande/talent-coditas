package com.talenta.job.controller;

import com.talenta.job.dto.response.ApplicationResponse;
import com.talenta.job.dto.response.InternalCandidateResponse;
import com.talenta.job.dto.response.InternalJobResponse;
import com.talenta.job.service.CandidateService;
import com.talenta.job.service.JobService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/internal")
public class InternalJobController {

    private final JobService jobService;
    private final CandidateService candidateService;

    @GetMapping("/jobs/{id}")
    public ResponseEntity<ApplicationResponse<InternalJobResponse>> getJobById(
            @PathVariable UUID id) {
        ApplicationResponse<InternalJobResponse> response = new ApplicationResponse<>(
                jobService.getInternalById(id));
        return ResponseEntity.ok(response);
    }

    @GetMapping("/candidates/user/{userId}")
    public ResponseEntity<ApplicationResponse<InternalCandidateResponse>> getCandidateByUserId(
            @PathVariable UUID userId) {
        ApplicationResponse<InternalCandidateResponse> response = new ApplicationResponse<>(
                candidateService.getByUserId(userId));
        return ResponseEntity.ok(response);
    }

    @GetMapping("/candidates/{id}")
    public ResponseEntity<ApplicationResponse<InternalCandidateResponse>> getCandidateById(
            @PathVariable UUID id) {
        ApplicationResponse<InternalCandidateResponse> response = new ApplicationResponse<>(
                candidateService.getById(id));
        return ResponseEntity.ok(response);
    }
}
