package com.talenta.job.controller;

import com.talenta.job.dto.request.CandidateRequest;
import com.talenta.job.dto.request.SkillRequest;
import com.talenta.job.dto.request.WorkExperienceRequest;
import com.talenta.job.dto.response.*;
import com.talenta.job.exception.ForbiddenException;
import com.talenta.job.service.CandidateService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/jobs/candidates")
public class CandidateController {

    private final CandidateService candidateService;

    @PutMapping("/me")
    public ResponseEntity<ApplicationResponse<CandidateResponse>> upsertProfile(
            @RequestHeader("X-User-Id") UUID userId,
            @RequestHeader("X-Role") String role,
            @RequestBody CandidateRequest request) {
        validateRole(role, "CANDIDATE");
        ApplicationResponse<CandidateResponse> response = new ApplicationResponse<>(
                candidateService.upsertProfile(userId, request));
        return ResponseEntity.ok(response);
    }

    @PostMapping("/me/skills")
    public ResponseEntity<ApplicationResponse<SkillResponse>> addSkill(
            @RequestHeader("X-User-Id") UUID userId,
            @RequestHeader("X-Role") String role,
            @Valid @RequestBody SkillRequest request) {
        validateRole(role, "CANDIDATE");
        ApplicationResponse<SkillResponse> response = new ApplicationResponse<>(
                candidateService.addSkill(userId, request));
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/me/experience")
    public ResponseEntity<ApplicationResponse<WorkExperienceResponse>> addWorkExperience(
            @RequestHeader("X-User-Id") UUID userId,
            @RequestHeader("X-Role") String role,
            @Valid @RequestBody WorkExperienceRequest request) {
        validateRole(role, "CANDIDATE");
        ApplicationResponse<WorkExperienceResponse> response = new ApplicationResponse<>(
                candidateService.addWorkExperience(userId, request));
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/me")
    public ResponseEntity<ApplicationResponse<CandidateResponse>> getProfile(
            @RequestHeader("X-User-Id") UUID userId,
            @RequestHeader("X-Role") String role) {
        validateRole(role, "CANDIDATE");
        ApplicationResponse<CandidateResponse> response = new ApplicationResponse<>(
                candidateService.getProfile(userId));
        return ResponseEntity.ok(response);
    }

    private void validateRole(String actual, String expected) {
        if (!expected.equals(actual)) {
            throw new ForbiddenException(expected + " only");
        }
    }
}
