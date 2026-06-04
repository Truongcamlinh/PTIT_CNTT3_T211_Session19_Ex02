package com.ex02;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.concurrent.TimeUnit;

@SpringBootApplication
public class Ex02Application {

    public static void main(String[] args) {
        SecureTokenService service = new SecureTokenService();

        String validToken = service.generateAccessToken("testUser");

        System.out.println("Valid Token: " + validToken);
        System.out.println("Valid Token status: " + service.validateToken(validToken));

        Claims claims = service.getClaims(validToken);

        Date issuedAt = claims.getIssuedAt();
        Date expiration = claims.getExpiration();

        long durationMs = expiration.getTime() - issuedAt.getTime();
        long durationMinutes = TimeUnit.MILLISECONDS.toMinutes(durationMs);

        System.out.println("Thời điểm tạo token: " + issuedAt);
        System.out.println("Thời điểm hết hạn token: " + expiration);
        System.out.println("Thời gian sống của token: " + durationMinutes + " phút");

        System.out.println("\n--- Attacker attempts ---");

        String fakeSecret = "fakeSecretKeyfakeSecretKeyfakeSecretKey123456";
        SecretKey attackerKey = Keys.hmacShaKeyFor(fakeSecret.getBytes());

        String forgedToken = Jwts.builder()
                .subject("admin")
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + TimeUnit.MINUTES.toMillis(15)))
                .signWith(attackerKey)
                .compact();

        System.out.println("Forged Admin Token: " + forgedToken);
        System.out.println("Forged Token status: " + service.validateToken(forgedToken));
    }
}