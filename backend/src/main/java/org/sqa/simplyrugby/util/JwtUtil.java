package org.sqa.simplyrugby.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.time.Duration;
import java.util.Arrays;
import java.util.Base64;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Component
public class JwtUtil {
    private static final Duration LIFETIME = Duration.ofHours(24);
    private final SecretKey signingKey;

    public JwtUtil() {
        this(System.getenv("JWT_SECRET"));
    }

    // Tests supply a temporary key without changing the process environment.
    JwtUtil(String base64Secret) {
        if (base64Secret == null || base64Secret.isBlank()) {
            throw new IllegalStateException("Set JWT_SECRET before starting Simply Rugby.");
        }
        byte[] keyBytes;
        try {
            keyBytes = Base64.getDecoder().decode(base64Secret);
        } catch (IllegalArgumentException ex) {
            throw new IllegalStateException("JWT_SECRET must use standard Base64 encoding.");
        }
        try {
            if (keyBytes.length < 64) {
                throw new IllegalStateException("JWT_SECRET must decode to at least 64 bytes for HS512.");
            }
            signingKey = new SecretKeySpec(keyBytes, "HmacSHA512");
        } finally {
            Arrays.fill(keyBytes, (byte) 0);
        }
    }

    public String generateToken(String memberId, String avatar, String name,
                                String roleName, String roleId) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("memberId", memberId);
        claims.put("avatar", avatar);
        claims.put("name", name);
        claims.put("roleName", roleName);
        claims.put("roleId", roleId);

        long now = System.currentTimeMillis();
        return Jwts.builder()
                .setClaims(claims)
                .setIssuedAt(new Date(now))
                .setExpiration(new Date(now + LIFETIME.toMillis()))
                .signWith(SignatureAlgorithm.HS512, signingKey)
                .compact();
    }

    public Claims getClaimsFromToken(String token) {
        Jws<Claims> signed = Jwts.parser()
                .setSigningKey(signingKey)
                .parseClaimsJws(token);
        if (!"HS512".equals(signed.getHeader().getAlgorithm())) {
            throw new JwtException("Unexpected signing algorithm.");
        }
        Claims claims = signed.getBody();
        if (claims.getExpiration() == null) {
            throw new JwtException("Missing token expiration.");
        }
        return claims;
    }

    public boolean validateToken(String token) {
        if (token == null || token.isBlank()) {
            return false;
        }
        try {
            getClaimsFromToken(token);
            return true;
        } catch (JwtException | IllegalArgumentException ex) {
            return false;
        }
    }

    public UserContext getUserContextFromToken(String token) {
        Claims claims = getClaimsFromToken(token);
        UserContext userContext = new UserContext();
        userContext.setMemberId(claims.get("memberId", String.class));
        userContext.setAvatar(claims.get("avatar", String.class));
        userContext.setName(claims.get("name", String.class));
        userContext.setRoleName(claims.get("roleName", String.class));
        userContext.setRoleId(claims.get("roleId", String.class));
        return userContext;
    }
}
