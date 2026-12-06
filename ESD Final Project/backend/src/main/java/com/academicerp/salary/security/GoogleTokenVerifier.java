package com.academicerp.salary.security;

import java.time.Duration;
import java.util.List;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.jwt.JwtTimestampValidator;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.stereotype.Component;

import com.academicerp.salary.config.AppProperties;
import com.academicerp.salary.exception.ApiException;

/**
 * Verifies a Google ID token (from Google Identity Services on the login page)
 * and returns the verified, lowercased email.
 *
 * Checks: RS256 signature against Google's public keys (JWKS), issuer,
 * audience = our client id, expiry (60 s clock skew), email_verified = true.
 *
 * The decoder is a private field, not a @Bean, so it cannot replace the
 * decoder for the app's own tokens (JwtConfig).
 */
@Component
public class GoogleTokenVerifier {

    private static final Logger log = LoggerFactory.getLogger(GoogleTokenVerifier.class);
    private static final String GOOGLE_JWKS = "https://www.googleapis.com/oauth2/v3/certs";
    private static final Set<String> GOOGLE_ISSUERS = Set.of("accounts.google.com", "https://accounts.google.com");

    private final NimbusJwtDecoder decoder;

    public GoogleTokenVerifier(AppProperties props) {
        String clientId = props.google() == null ? null : props.google().clientId();
        if (clientId == null || clientId.isBlank()) {
            log.warn("app.google.client-id is not set: every Google login will be rejected");
        }

        this.decoder = NimbusJwtDecoder.withJwkSetUri(GOOGLE_JWKS)
                .jwsAlgorithm(SignatureAlgorithm.RS256)
                .build();

        OAuth2TokenValidator<Jwt> issuer = jwt -> GOOGLE_ISSUERS.contains(String.valueOf(jwt.getClaims().get("iss")))
                ? OAuth2TokenValidatorResult.success()
                : OAuth2TokenValidatorResult.failure(new OAuth2Error("invalid_token", "Wrong issuer", null));

        OAuth2TokenValidator<Jwt> audience = jwt -> {
            List<String> aud = jwt.getAudience();
            return clientId != null && !clientId.isBlank() && aud != null && aud.contains(clientId)
                    ? OAuth2TokenValidatorResult.success()
                    : OAuth2TokenValidatorResult.failure(new OAuth2Error("invalid_token", "Wrong audience", null));
        };

        // setJwtValidator replaces the defaults, so the timestamp check is added back by hand.
        decoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(
                new JwtTimestampValidator(Duration.ofSeconds(60)), issuer, audience));
    }

    public String verifyAndGetEmail(String idToken) {
        Jwt jwt;
        try {
            jwt = decoder.decode(idToken);
        } catch (JwtException ex) {
            log.info("Rejected Google token: {}", ex.getMessage());
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Invalid Google token");
        }

        Object verified = jwt.getClaims().get("email_verified");
        boolean emailVerified = Boolean.TRUE.equals(verified) || "true".equals(String.valueOf(verified));
        String email = jwt.getClaimAsString("email");
        if (!emailVerified || email == null || email.isBlank()) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Google account email is not verified");
        }
        return email.trim().toLowerCase();
    }
}
