package com.linxian.util;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Component
public class JwtUtil {

    @Value("${app.jwt.secret}")
    private String secret;

    @Value("${app.jwt.expiration-days}")
    private int expirationDays;

    /** B端 token 有效期（小时），默认 2 小时 */
    @Value("${app.jwt.admin-expiration-hours:2}")
    private int adminExpirationHours;

    private SecretKey getKey() {
        byte[] keyBytes = secret.getBytes(StandardCharsets.UTF_8);
        if (keyBytes.length < 32) {
            byte[] padded = new byte[32];
            System.arraycopy(keyBytes, 0, padded, 0, keyBytes.length);
            keyBytes = padded;
        }
        return Keys.hmacShaKeyFor(keyBytes);
    }

    /** C端/核销端 token 签发（7天，不设 role） */
    public String generateToken(Long userId, String account) {
        Date now = new Date();
        Date expiration = new Date(now.getTime() + expirationDays * 24L * 3600 * 1000);
        return Jwts.builder()
                .setSubject(String.valueOf(userId))
                .claim("account", account)
                .setIssuedAt(now)
                .setExpiration(expiration)
                .signWith(getKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    /** B端 token 签发（含 role claim，默认 2 小时） */
    public String generateToken(Long userId, String account, String role) {
        Date now = new Date();
        Date expiration = new Date(now.getTime() + adminExpirationHours * 3600L * 1000);
        return Jwts.builder()
                .setSubject(String.valueOf(userId))
                .claim("account", account)
                .claim("role", role)
                .setIssuedAt(now)
                .setExpiration(expiration)
                .signWith(getKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    /** 解析 token 返回 Claims；解析失败抛异常 */
    public Claims getClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    /** Returns userId; throws if invalid/expired */
    public Long validateAndGetUserId(String token) {
        Claims claims = getClaims(token);
        return Long.valueOf(claims.getSubject());
    }

    /** 从 token 中提取角色 */
    public String getRole(String token) {
        Claims claims = getClaims(token);
        Object role = claims.get("role");
        return role != null ? role.toString() : null;
    }

    public Date getExpireAt(String token) {
        Claims claims = getClaims(token);
        return claims.getExpiration();
    }
}
