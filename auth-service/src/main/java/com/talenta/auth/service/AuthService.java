package com.talenta.auth.service;

import com.talenta.auth.dto.request.ChangeRoleRequest;
import com.talenta.auth.dto.request.BootstrapAdminRequest;
import com.talenta.auth.dto.request.CreateAccountRequest;
import com.talenta.auth.dto.request.AdminLoginRequest;
import com.talenta.auth.dto.response.AccountResponse;
import com.talenta.auth.dto.response.SingleResponse;
import com.talenta.auth.dto.response.TokenResponse;
import com.talenta.auth.entity.Account;
import com.talenta.auth.entity.OtpCode;
import com.talenta.auth.entity.RefreshToken;
import com.talenta.auth.enums.RoleType;
import com.talenta.auth.exception.AlreadyExistException;
import com.talenta.auth.exception.AuthenticationException;
import com.talenta.auth.exception.ForbiddenException;
import com.talenta.auth.exception.NotFoundException;
import com.talenta.auth.repository.AccountRepository;
import com.talenta.auth.repository.OtpRepository;
import com.talenta.auth.repository.RefreshTokenRepository;
import com.talenta.auth.util.JwtUtil;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.HexFormat;
import java.util.Locale;
import java.util.UUID;

import static com.talenta.auth.constants.AuthConstants.*;
import static com.talenta.auth.constants.ExceptionConstants.*;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AccountRepository accountRepository;
    private final OtpRepository otpRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final JwtUtil jwtUtil;
    private final EmailService emailService;
    private final PasswordEncoder passwordEncoder;
    private final SecureRandom random = new SecureRandom();

    @Transactional
    public SingleResponse requestCode(String email) {
        Account account = accountRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new NotFoundException(ACCOUNT + NOT_FOUND));

        if (!account.isActive()) {
            throw new ForbiddenException("Account is inactive");
        }

        String code = "%06d".formatted(random.nextInt(1_000_000));

        OtpCode otpCode = OtpCode.builder()
                .email(account.getEmail())
                .code(code)
                .expiresAt(Instant.now().plusSeconds(600))
                .used(false)
                .build();

        otpRepository.save(otpCode);

        emailService.send(account.getEmail(), OTP_EMAIL_SUBJECT, OTP_EMAIL_TEXT.formatted(code));

        return SingleResponse.builder()
                .message(OTP_SENT)
                .build();
    }

    @Transactional
    public TokenResponse verify(String email, String code) {
        OtpCode otpCode = otpRepository.findTopByEmailOrderByCreatedAtDesc(email)
                .orElseThrow(() -> new AuthenticationException(INVALID_OTP));

        if (otpCode.isUsed() || otpCode.getExpiresAt().isBefore(Instant.now()) || !otpCode.getCode().equals(code)) {
            throw new AuthenticationException(INVALID_OTP);
        }

        otpCode.setUsed(true);
        otpRepository.save(otpCode);

        Account account = accountRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new NotFoundException(ACCOUNT + NOT_FOUND));

        return issue(account);
    }

    @Transactional
    public TokenResponse refresh(String rawToken) {
        String tokenHash = hash(rawToken);
        RefreshToken refreshToken = refreshTokenRepository.findByTokenHash(tokenHash)
                .orElseThrow(() -> new AuthenticationException("Invalid refresh token"));

        if (refreshToken.isRevoked() || refreshToken.getExpiresAt().isBefore(Instant.now())) {
            throw new AuthenticationException("Expired or revoked refresh token");
        }

        refreshToken.setRevoked(true);
        refreshTokenRepository.save(refreshToken);

        Account account = accountRepository.findById(refreshToken.getUserId())
                .orElseThrow(() -> new NotFoundException(ACCOUNT + NOT_FOUND));

        return issue(account);
    }

    @Transactional
    public SingleResponse logout(String rawToken) {
        String tokenHash = hash(rawToken);
        refreshTokenRepository.findByTokenHash(tokenHash).ifPresent(token -> {
            token.setRevoked(true);
            refreshTokenRepository.save(token);
        });

        return SingleResponse.builder()
                .message(LOGOUT_SUCCESS)
                .build();
    }

    @Transactional
    public AccountResponse bootstrap(BootstrapAdminRequest request) {
        if (accountRepository.existsByRole(RoleType.ADMIN)) {
            throw new AlreadyExistException("Admin account" + EXIST);
        }

        Account account = Account.builder()
                .email(request.getEmail().toLowerCase(Locale.ROOT))
                .role(RoleType.ADMIN)
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .active(true)
                .build();
        account = accountRepository.save(account);
        return AccountResponse.of(account);
    }

    @Transactional
    public TokenResponse loginAdmin(AdminLoginRequest request) {
        Account account = accountRepository.findByEmailIgnoreCase(request.getEmail())
                .orElseThrow(() -> new AuthenticationException("Invalid admin credentials"));

        if (!account.isActive()
                || account.getRole() != RoleType.ADMIN
                || account.getPasswordHash() == null
                || !passwordEncoder.matches(request.getPassword(), account.getPasswordHash())) {
            throw new AuthenticationException("Invalid admin credentials");
        }

        return issue(account);
    }

    @Transactional
    public AccountResponse createByAdmin(CreateAccountRequest request) {
        if (request.getRole() == RoleType.ADMIN) {
            throw new ForbiddenException("Use bootstrap endpoint to create the initial admin");
        }

        if (accountRepository.findByEmailIgnoreCase(request.getEmail()).isPresent()) {
            throw new AlreadyExistException(ACCOUNT + EXIST);
        }

        Account account = createAccount(request, request.getRole());

        emailService.send(account.getEmail(), "Welcome to Talenta", WELCOME_MSG);

        return AccountResponse.of(account);
    }

    @Transactional
    public AccountResponse changeRole(UUID id, ChangeRoleRequest request) {
        if (request.getRole() == RoleType.ADMIN) {
            throw new ForbiddenException("Admin role can only be set via bootstrap");
        }

        Account account = accountRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(ACCOUNT + NOT_FOUND));

        account.setRole(request.getRole());
        accountRepository.save(account);

        return AccountResponse.of(account);
    }

    @Transactional
    public SingleResponse deactivate(UUID id) {
        Account account = accountRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(ACCOUNT + NOT_FOUND));

        account.setActive(false);
        accountRepository.save(account);

        return SingleResponse.builder()
                .message(ACCOUNT_DEACTIVATED)
                .build();
    }

    public AccountResponse getAccount(UUID id) {
        Account account = accountRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(ACCOUNT + NOT_FOUND));
        return AccountResponse.of(account);
    }

    private Account createAccount(CreateAccountRequest request, RoleType role) {
        Account account = Account.builder()
                .email(request.getEmail().toLowerCase(Locale.ROOT))
                .role(role)
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .active(true)
                .build();
        return accountRepository.save(account);
    }

    private TokenResponse issue(Account account) {
        TokenResponse tokens = jwtUtil.generateTokens(account);

        RefreshToken refreshToken = RefreshToken.builder()
                .userId(account.getId())
                .tokenHash(hash(tokens.getRefreshToken()))
                .expiresAt(Instant.now().plus(Duration.ofDays(7)))
                .revoked(false)
                .build();

        refreshTokenRepository.save(refreshToken);

        return tokens;
    }

    private String hash(String value) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(value.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (Exception e) {
            throw new IllegalStateException("Hashing failed", e);
        }
    }

}
