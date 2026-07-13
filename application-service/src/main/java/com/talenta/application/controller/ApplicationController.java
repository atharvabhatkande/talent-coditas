package com.talenta.application.controller;

import com.talenta.application.dto.request.OfferRequest;
import com.talenta.application.dto.request.OfferRespondRequest;
import com.talenta.application.dto.request.StatusUpdateRequest;
import com.talenta.application.dto.request.SubmitApplicationRequest;
import com.talenta.application.dto.response.ApplicationDetailResponse;
import com.talenta.application.dto.response.ApplicationResponse;
import com.talenta.application.dto.response.OfferResponse;
import com.talenta.application.dto.response.SingleResponse;
import com.talenta.application.exception.ForbiddenException;
import com.talenta.application.service.ApplicationWorkflowService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/applications")
public class ApplicationController {

    private final ApplicationWorkflowService applicationWorkflowService;

    @PostMapping
    public ResponseEntity<ApplicationResponse<ApplicationDetailResponse>> submit(
            @RequestHeader("X-User-Id") UUID userId,
            @RequestHeader("X-Role") String role,
            @Valid @RequestBody SubmitApplicationRequest request) {
        requireRole(role, "CANDIDATE");
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApplicationResponse<>(applicationWorkflowService.submit(userId, request)));
    }

    @GetMapping("/me")
    public ResponseEntity<ApplicationResponse<List<ApplicationDetailResponse>>> getMine(
            @RequestHeader("X-User-Id") UUID userId,
            @RequestHeader("X-Role") String role) {
        requireRole(role, "CANDIDATE");
        return ResponseEntity.ok(new ApplicationResponse<>(applicationWorkflowService.getForCandidate(userId)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApplicationResponse<ApplicationDetailResponse>> getById(
            @RequestHeader("X-User-Id") UUID userId,
            @RequestHeader("X-Role") String role,
            @PathVariable UUID id) {
        return ResponseEntity.ok(new ApplicationResponse<>(applicationWorkflowService.getById(userId, role, id)));
    }

    @GetMapping("/job/{jobId}")
    public ResponseEntity<ApplicationResponse<List<ApplicationDetailResponse>>> getForJob(
            @RequestHeader("X-User-Id") UUID userId,
            @RequestHeader("X-Role") String role,
            @PathVariable UUID jobId) {
        requireRole(role, "RECRUITER");
        return ResponseEntity.ok(new ApplicationResponse<>(applicationWorkflowService.getForRecruiterJob(userId, jobId)));
    }

    @GetMapping("/admin/all")
    public ResponseEntity<ApplicationResponse<List<ApplicationDetailResponse>>> getAll(
            @RequestHeader("X-Role") String role) {
        requireRole(role, "ADMIN");
        return ResponseEntity.ok(new ApplicationResponse<>(applicationWorkflowService.getAll()));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ApplicationResponse<SingleResponse>> updateStatus(
            @RequestHeader("X-User-Id") UUID userId,
            @RequestHeader("X-Role") String role,
            @PathVariable UUID id,
            @Valid @RequestBody StatusUpdateRequest request) {
        requireRole(role, "RECRUITER");
        return ResponseEntity.ok(new ApplicationResponse<>(applicationWorkflowService.updateStatus(userId, id, request)));
    }

    @PostMapping("/{id}/offer")
    public ResponseEntity<ApplicationResponse<OfferResponse>> createOffer(
            @RequestHeader("X-User-Id") UUID userId,
            @RequestHeader("X-Role") String role,
            @PathVariable UUID id,
            @Valid @RequestBody OfferRequest request) {
        requireRole(role, "RECRUITER");
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApplicationResponse<>(applicationWorkflowService.createOffer(userId, id, request)));
    }

    @PatchMapping("/{id}/offer/respond")
    public ResponseEntity<ApplicationResponse<OfferResponse>> respondToOffer(
            @RequestHeader("X-User-Id") UUID userId,
            @RequestHeader("X-Role") String role,
            @PathVariable UUID id,
            @Valid @RequestBody OfferRespondRequest request) {
        requireRole(role, "CANDIDATE");
        return ResponseEntity.ok(new ApplicationResponse<>(applicationWorkflowService.respondToOffer(userId, id, request)));
    }

    private void requireRole(String actual, String expected) {
        if (!expected.equals(actual)) {
            throw new ForbiddenException(expected + " only");
        }
    }
}
