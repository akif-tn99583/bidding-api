package com.technonext.ridesharing.biddingservice.security.jwt;

import com.technonext.ridesharing.biddingservice.security.config.TokenProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.*;

@Component
@Log4j2
@RequiredArgsConstructor
public class JwtTokenProvider {

    // JWT Claim constants
    private static final String CLAIM_USER_ID = "user_id";
    private static final String CLAIM_USER_TYPE = "user_type";
    private static final String CLAIM_DEVICE_ID = "device_id";
    private static final String CLAIM_PHONE_NUMBER = "phone_number";
    private static final String CLAIM_ROLES = "roles";
    private static final String CLAIM_TOKEN_TYPE = "token_type";
    private static final String TOKEN_TYPE_REFRESH = "refresh";

    private final TokenProperties tokenProperties;

    private SecretKey key;

    @PostConstruct
    public void init() {
        byte[] keyBytes = Base64.getDecoder().decode(tokenProperties.getSecretKey());
        this.key = Keys.hmacShaKeyFor(keyBytes);
    }

    public String createAccessToken(String userId, String userType, List<String> roles,
                                    String deviceId) {
        Date now = new Date();
        Date validity = new Date(now.getTime() + tokenProperties.getAccessTokenExpiration());

        Map<String, Object> claims = new HashMap<>();
        claims.put(CLAIM_USER_ID, userId);
        claims.put(CLAIM_USER_TYPE, userType);
        claims.put(CLAIM_DEVICE_ID, deviceId);
        claims.put(CLAIM_ROLES, roles);

        return Jwts.builder()
            .claims(claims)
            .subject(userId)
            .issuedAt(now)
            .expiration(validity)
            .signWith(key)
            .compact();
    }

    public String createRefreshToken(String userId, String deviceId) {
        Date now = new Date();
        Date validity = new Date(now.getTime() + tokenProperties.getRefreshTokenExpiration());

        Map<String, Object> claims = new HashMap<>();
        claims.put(CLAIM_USER_ID, userId);
        claims.put(CLAIM_DEVICE_ID, deviceId);
        claims.put(CLAIM_TOKEN_TYPE, TOKEN_TYPE_REFRESH);

        return Jwts.builder()
            .claims(claims)
            .subject(userId)
            .issuedAt(now)
            .expiration(validity)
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
        } catch (JwtException e) {
            log.error("JWT token validation failed: {}", e.getMessage());
        } catch (IllegalArgumentException e) {
            log.error("JWT claims string is empty: {}", e.getMessage());
        }
        return false;
    }

    private Claims getAllClaimsFromToken(String token) {
        return Jwts.parser()
            .verifyWith(key)
            .build()
            .parseSignedClaims(token)
            .getPayload();
    }

    public String getUsernameFromToken(String token) {
        return getAllClaimsFromToken(token).getSubject();
    }

    public List<SimpleGrantedAuthority> getAuthorities(String token) {
        Claims claims = getAllClaimsFromToken(token);

        @SuppressWarnings("unchecked")
        List<String> roles = (List<String>) claims.get(CLAIM_ROLES);

        if (roles == null) {
            return new ArrayList<>();
        }

        return roles.stream()
            .map(SimpleGrantedAuthority::new)
            .toList();
    }

    public String getUserIdFromToken(String token) {
        return getAllClaimsFromToken(token).get(CLAIM_USER_ID, String.class);
    }

    public String getDeviceIdFromToken(String token) {
        return getAllClaimsFromToken(token).get(CLAIM_DEVICE_ID, String.class);
    }

    public String getUserTypeFromToken(String token) {
        return getAllClaimsFromToken(token).get(CLAIM_USER_TYPE, String.class);
    }

    public String getMobileNumberFromToken(String token) {
        return getAllClaimsFromToken(token).get(CLAIM_PHONE_NUMBER, String.class);
    }
}