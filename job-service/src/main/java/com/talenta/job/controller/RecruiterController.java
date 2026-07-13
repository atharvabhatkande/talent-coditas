package com.talenta.job.controller;

import com.talenta.job.dto.request.RecruiterRequest;
import com.talenta.job.dto.response.ApplicationResponse;
import com.talenta.job.dto.response.RecruiterResponse;
import com.talenta.job.exception.ForbiddenException;
import com.talenta.job.service.RecruiterService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/jobs/recruiters")
public class RecruiterController {

    private final RecruiterService recruiterService;

    @PutMapping("/me")
    public ResponseEntity<ApplicationResponse<RecruiterResponse>> upsertProfile(
            @RequestHeader("X-User-Id") UUID userId,
            @RequestHeader("X-Role") String role,
            @Valid @RequestBody RecruiterRequest request) {
        validateRole(role, "RECRUITER");
        ApplicationResponse<RecruiterResponse> response = new ApplicationResponse<>(
                recruiterService.upsertProfile(userId, request));
        return ResponseEntity.ok(response);
    }

    @GetMapping("/me")
    public ResponseEntity<ApplicationResponse<RecruiterResponse>> getProfile(
            @RequestHeader("X-User-Id") UUID userId,
            @RequestHeader("X-Role") String role) {
        validateRole(role, "RECRUITER");
        ApplicationResponse<RecruiterResponse> response = new ApplicationResponse<>(
                recruiterService.getProfile(userId));
        return ResponseEntity.ok(response);
    }

    private void validateRole(String actual, String expected) {
        if (!expected.equals(actual)) {
            throw new ForbiddenException(expected + " only");
        }
    }
}
