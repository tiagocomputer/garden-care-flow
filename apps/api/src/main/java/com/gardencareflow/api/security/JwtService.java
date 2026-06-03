package com.gardencareflow.api.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;

/** Geração e validação de tokens JWT (HS256). */
@Service
public class JwtService {

    private static final String TOKEN_TYPE_CLAIM = "type";
    private static final String EMAIL_CLAIM = "email";
    private static final String ACCESS = "access";
    private static final String REFRESH = "refresh";

    private final SecretKey key;
    private final JwtProperties properties;

    public JwtService(JwtProperties properties) {
        this.properties = properties;
        this.key = Keys.hmacShaKeyFor(properties.secret().getBytes(StandardCharsets.UTF_8));
    }

    public String generateAccessToken(UUID userId, String email) {
        return build(userId, email, ACCESS, properties.accessTokenTtl().toSeconds());
    }

    public String generateRefreshToken(UUID userId, String email) {
        return build(userId, email, REFRESH, properties.refreshTokenTtl().toSeconds());
    }

    public long accessTokenTtlSeconds() {
        return properties.accessTokenTtl().toSeconds();
    }

    private String build(UUID userId, String email, String type, long ttlSeconds) {
        Instant now = Instant.now();
        return Jwts.builder()
                .subject(userId.toString())
                .claim(EMAIL_CLAIM, email)
                .claim(TOKEN_TYPE_CLAIM, type)
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plusSeconds(ttlSeconds)))
                .signWith(key)
                .compact();
    }

    public Claims parse(String token) {
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public boolean isRefreshToken(Claims claims) {
        return REFRESH.equals(claims.get(TOKEN_TYPE_CLAIM, String.class));
    }

    public boolean isAccessToken(Claims claims) {
        return ACCESS.equals(claims.get(TOKEN_TYPE_CLAIM, String.class));
    }
}
