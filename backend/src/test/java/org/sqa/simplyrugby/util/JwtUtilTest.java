package org.sqa.simplyrugby.util;

import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.Test;

import java.security.SecureRandom;
import java.time.Duration;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.*;

class JwtUtilTest {
    private static String temporaryKey(int byteCount) {
        byte[] bytes = new byte[byteCount];
        new SecureRandom().nextBytes(bytes);
        return Base64.getEncoder().encodeToString(bytes);
    }

    private static String token(JwtUtil jwt) {
        return jwt.generateToken("member-1", "avatar.png", "Demo Player", "Player Member", "role-1");
    }

    @Test
    void keepsMemberDetailsAndLifetime() {
        String key = temporaryKey(64);
        String token = token(new JwtUtil(key));
        JwtUtil verifier = new JwtUtil(key);
        assertTrue(verifier.validateToken(token));
        Claims claims = verifier.getClaimsFromToken(token);
        assertEquals("member-1", claims.get("memberId", String.class));
        assertEquals("avatar.png", claims.get("avatar", String.class));
        assertEquals("Demo Player", claims.get("name", String.class));
        assertEquals("Player Member", claims.get("roleName", String.class));
        assertEquals("role-1", claims.get("roleId", String.class));
        assertEquals(Duration.ofHours(24).toMillis(),
                claims.getExpiration().getTime() - claims.getIssuedAt().getTime());
        assertNotNull(verifier.getUserContextFromToken(token));
    }

    @Test
    void rejectsTokensAfterKeyRotation() {
        String previous = token(new JwtUtil(temporaryKey(64)));
        JwtUtil current = new JwtUtil(temporaryKey(64));
        assertFalse(current.validateToken(previous));
    }

    @Test
    void rejectsMissingAndMalformedTokens() {
        JwtUtil jwt = new JwtUtil(temporaryKey(64));
        assertFalse(jwt.validateToken(null));
        assertFalse(jwt.validateToken(" "));
        assertFalse(jwt.validateToken("not-a-jwt"));
    }

    @Test
    void requiresValidKeyConfiguration() {
        assertThrows(IllegalStateException.class, () -> new JwtUtil(null));
        assertThrows(IllegalStateException.class, () -> new JwtUtil("  "));
        assertThrows(IllegalStateException.class, () -> new JwtUtil("invalid!"));
        assertThrows(IllegalStateException.class, () -> new JwtUtil(temporaryKey(63)));
        assertDoesNotThrow(() -> { new JwtUtil(temporaryKey(64)); });
    }
}
