package com.niyolpaki.cafe.config;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;

@Service
public class JwtService {

    public static final String ACCESS = "access";
    public static final String REFRESH = "refresh";

    private final JwtProperties properties;
    private final SecretKey key;

    public JwtService(JwtProperties properties) {
        this.properties = properties;
        byte[] bytes = properties.secret().getBytes(StandardCharsets.UTF_8);
        if (bytes.length < 32) {
            throw new IllegalStateException("app.jwt.secret debe tener al menos 32 bytes");
        }
        this.key = Keys.hmacShaKeyFor(bytes);
    }

    public String generateAccessToken(String username, String role) {
        return build(username, role, ACCESS, properties.accessMinutes() * 60);
    }

    public String generateRefreshToken(String username, String role) {
        return build(username, role, REFRESH, properties.refreshDays() * 24 * 60 * 60);
    }

    public String extractUsername(String token) {
        return parse(token).getSubject();
    }

    public boolean isRefreshToken(String token) {
        return REFRESH.equals(parse(token).get("typ", String.class));
    }

    public boolean isTokenValid(String token, UserDetails userDetails) {
        try {
            Claims claims = parse(token);
            String type = claims.get("typ", String.class);
            return ACCESS.equals(type)
                    && userDetails.getUsername().equals(claims.getSubject())
                    && claims.getExpiration().after(new Date());
        } catch (JwtException | IllegalArgumentException ex) {
            return false;
        }
    }

    public Claims parseRefresh(String token) {
        Claims claims = parse(token);
        if (!REFRESH.equals(claims.get("typ", String.class))) {
            throw new JwtException("El token no es de refresco");
        }
        return claims;
    }

    private String build(String username, String role, String type, long seconds) {
        Instant now = Instant.now();
        return Jwts.builder()
                .subject(username)
                .claim("role", role)
                .claim("typ", type)
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plusSeconds(seconds)))
                .signWith(key)
                .compact();
    }

    private Claims parse(String token) {
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
