package com.talenta.auth.util;

import com.talenta.auth.dto.response.TokenResponse;
import com.talenta.auth.entity.Account;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.UUID;

@Component
public class JwtUtil {

    private final long accessExpiration;
    private final SecretKey key;

    public JwtUtil(
            @Value("${jwt.accessExpiration}") long accessExpiration,
            @Value("${jwt.secret}") String secret) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.accessExpiration = accessExpiration;
    }

    public TokenResponse generateTokens(Account account) {
        String accessToken = generateJwtToken(account.getId(), account.getRole().name(), account.getEmail());
        String refreshToken = generateRefreshToken();

        return TokenResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .userId(account.getId())
                .role(account.getRole().name())
                .build();
    }

    public String generateJwtToken(UUID userId, String role, String email) {
        return Jwts.builder()
                .setSubject(userId.toString())
                .setIssuer("TalentaApp")
                .setIssuedAt(new Date())
                .claim("role", role)
                .claim("email", email)
                .setExpiration(new Date(System.currentTimeMillis() + accessExpiration))
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    private String generateRefreshToken() {
        return UUID.randomUUID().toString();
    }
}
