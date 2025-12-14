package com.example.springboot.util;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.Claims;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;

public class JwtUtils {
    private static final String SECRET = "a-very-long-secret-key-for-hmac-sha-256-mental-health-system-2025";
    private static final long EXPIRATION_MS = 7L * 24 * 60 * 60 * 1000; // 7天

    private static Key key() {
        return Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8));
    }

    public static String generateToken(Long userId, String username, String role) {
        Date now = new Date();
        Date exp = new Date(now.getTime() + EXPIRATION_MS);
        return Jwts.builder()
                .setSubject(String.valueOf(userId))
                .claim("username", username)
                .claim("role", role)
                .setIssuedAt(now)
                .setExpiration(exp)
                .signWith(key(), SignatureAlgorithm.HS256)
                .compact();
    }

    // 解析并返回 Claims
    public static Claims parseToken(String token) {
        if (token == null || token.isEmpty()) return null;
        String t = token.startsWith("Bearer ") ? token.substring(7) : token;
        try {
            return Jwts.parserBuilder().setSigningKey(key()).build().parseClaimsJws(t).getBody();
        } catch (Exception e) {
            return null;
        }
    }

    public static Long getUserIdFromToken(String token) {
        Claims claims = parseToken(token);
        if (claims == null) return null;
        try {
            return Long.valueOf(claims.getSubject());
        } catch (Exception e) {
            return null;
        }
    }

    public static String getUsernameFromToken(String token) {
        Claims claims = parseToken(token);
        return claims == null ? null : String.valueOf(claims.get("username"));
    }

    public static String getRoleFromToken(String token) {
        Claims claims = parseToken(token);
        return claims == null ? null : String.valueOf(claims.get("role"));
    }
}