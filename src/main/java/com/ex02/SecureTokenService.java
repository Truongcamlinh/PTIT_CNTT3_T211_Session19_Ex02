package com.ex02;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.concurrent.TimeUnit;

public class SecureTokenService {

    private static final long ACCESS_TOKEN_EXPIRATION_MINUTES = 15;

    private final SecretKey key;

    public SecureTokenService() {
        String secret = System.getenv("JWT_SECRET_KEY");

        if (secret == null || secret.length() < 32) {
            throw new IllegalArgumentException(
                    "JWT_SECRET_KEY phải tồn tại và có ít nhất 32 ký tự"
            );
        }

        this.key = Keys.hmacShaKeyFor(secret.getBytes());
    }

    public String generateAccessToken(String username) {
        Date now = new Date();
        Date expiryDate = new Date(
                now.getTime() + TimeUnit.MINUTES.toMillis(ACCESS_TOKEN_EXPIRATION_MINUTES)
        );

        return Jwts.builder()
                .subject(username)
                .issuedAt(now)
                .expiration(expiryDate)
                .signWith(key)
                .compact();
    }

    public boolean validateToken(String token) {
        try {
            Jwts.parser()
                    .verifyWith(key)
                    .build()
                    .parseSignedClaims(token);

            return true;
        } catch (Exception e) {
            System.out.println("Token validation failed: " + e.getMessage());
            return false;
        }
    }

    public Claims getClaims(String token) {
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}