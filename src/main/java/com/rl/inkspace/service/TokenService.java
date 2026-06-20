package com.rl.inkspace.service;

import com.rl.inkspace.entity.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
public class TokenService {

    @Value("${jwt.access.token.secret}")
    private String accessTokenSecret;

    @Value("${jwt.refresh.token.secret}")
    private String refreshTokenSecret;

    public String generateAccessToken(User user) {
        return Jwts.builder()
                .subject(user.getId())
                .claim("email", user.getEmail())
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + 1000 * 60 * 15))
                .signWith(Keys.hmacShaKeyFor(accessTokenSecret.getBytes()))
                .compact();
    }

    public String generateRefreshToken(User user) {
        return Jwts.builder()
                .subject(user.getId())
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + 1000 * 60 * 60 * 24 * 7))
                .signWith(Keys.hmacShaKeyFor(refreshTokenSecret.getBytes()))
                .compact();
    }

    public String extractEmailFromAccessToken(String token) {
        Claims claims = getAccessTokenClaims(token);
        return claims.get("email", String.class);
    }

    public Claims getAccessTokenClaims(String token) {
        return Jwts.parser()
                .verifyWith(Keys.hmacShaKeyFor(accessTokenSecret.getBytes()))
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
