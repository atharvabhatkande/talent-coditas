package com.talenta.auth.controller;

import com.talenta.auth.dto.request.*;
import com.talenta.auth.dto.response.*;
import com.talenta.auth.exception.ForbiddenException;
import com.talenta.auth.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/request-code")
    public ResponseEntity<ApplicationResponse<SingleResponse>> requestCode(
            @Valid @RequestBody RequestCodeRequest request) {
        ApplicationResponse<SingleResponse> response = new ApplicationResponse<>(
                authService.requestCode(request.getEmail()));
        return ResponseEntity.ok(response);
    }

    @PostMapping("/verify-code")
    public ResponseEntity<ApplicationResponse<TokenResponse>> verifyCode(
            @Valid @RequestBody VerifyCodeRequest request) {
        ApplicationResponse<TokenResponse> response = new ApplicationResponse<>(
                authService.verify(request.getEmail(), request.getCode()));
        return ResponseEntity.ok(response);
    }

    @PostMapping("/refresh")
    public ResponseEntity<ApplicationResponse<TokenResponse>> refresh(
            @Valid @RequestBody RefreshRequest request) {
        ApplicationResponse<TokenResponse> response = new ApplicationResponse<>(
                authService.refresh(request.getRefreshToken()));
        return ResponseEntity.ok(response);
    }

    @PostMapping("/logout")
    public ResponseEntity<ApplicationResponse<SingleResponse>> logout(
            @Valid @RequestBody RefreshRequest request) {
        ApplicationResponse<SingleResponse> response = new ApplicationResponse<>(
                authService.logout(request.getRefreshToken()));
        return ResponseEntity.ok(response);
    }

    @PostMapping("/bootstrap-admin")
    public ResponseEntity<ApplicationResponse<AccountResponse>> bootstrapAdmin(
            @Valid @RequestBody BootstrapAdminRequest request) {
        ApplicationResponse<AccountResponse> response = new ApplicationResponse<>(
                authService.bootstrap(request));
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/admin/login")
    public ResponseEntity<ApplicationResponse<TokenResponse>> adminLogin(
            @Valid @RequestBody AdminLoginRequest request) {
        ApplicationResponse<TokenResponse> response = new ApplicationResponse<>(
                authService.loginAdmin(request));
        return ResponseEntity.ok(response);
    }

    @PostMapping("/admin/users")
    public ResponseEntity<ApplicationResponse<AccountResponse>> createUser(
            @RequestHeader(value = "X-Role", required = false) String role,
            @Valid @RequestBody CreateAccountRequest request) {
        requireAdmin(role);
        ApplicationResponse<AccountResponse> response = new ApplicationResponse<>(
                authService.createByAdmin(request));
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PatchMapping("/admin/users/{id}/role")
    public ResponseEntity<ApplicationResponse<AccountResponse>> changeRole(
            @RequestHeader(value = "X-Role", required = false) String role,
            @PathVariable UUID id,
            @Valid @RequestBody ChangeRoleRequest request) {
        requireAdmin(role);
        ApplicationResponse<AccountResponse> response = new ApplicationResponse<>(
                authService.changeRole(id, request));
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/admin/users/{id}")
    public ResponseEntity<ApplicationResponse<SingleResponse>> deactivateUser(
            @RequestHeader(value = "X-Role", required = false) String role,
            @PathVariable UUID id) {
        requireAdmin(role);
        ApplicationResponse<SingleResponse> response = new ApplicationResponse<>(
                authService.deactivate(id));
        return ResponseEntity.ok(response);
    }

    @GetMapping("/internal/accounts/{id}")
    public ResponseEntity<ApplicationResponse<AccountResponse>> getAccount(
            @PathVariable UUID id) {
        ApplicationResponse<AccountResponse> response = new ApplicationResponse<>(
                authService.getAccount(id));
        return ResponseEntity.ok(response);
    }

    private void requireAdmin(String role) {
        if (!"ADMIN".equals(role)) {
            throw new ForbiddenException("Admin role is required");
        }
    }
}
