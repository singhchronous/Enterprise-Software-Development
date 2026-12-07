package com.academicerp.salary.security;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Component;

/**
 * Tokens revoked by logout, kept by their "jti" until they would have expired
 * anyway. In memory: a restart forgets them, which is acceptable because
 * tokens live for one hour.
 */
@Component
public class TokenDenylist {

    private final Map<String, Instant> revoked = new ConcurrentHashMap<>();

    public void revoke(String jti, Instant expiresAt) {
        if (jti != null) {
            revoked.put(jti, expiresAt == null ? Instant.now().plusSeconds(3600) : expiresAt);
        }
        prune();
    }

    public boolean isRevoked(String jti) {
        return jti != null && revoked.containsKey(jti);
    }

    private void prune() {
        Instant now = Instant.now();
        revoked.values().removeIf(expiry -> expiry.isBefore(now));
    }
}
