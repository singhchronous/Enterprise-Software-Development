package com.academicerp.salary.config;

import java.util.List;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Every "app.*" setting from application.properties, in one place.
 */
@ConfigurationProperties(prefix = "app")
public record AppProperties(Google google, Jwt jwt, Cors cors, DevLogin devLogin) {

    /** OAuth client id from Google Cloud Console; ID tokens must carry it as "aud". */
    public record Google(String clientId) {
    }

    /** HS256 secret (at least 32 bytes) and lifetime of the app's own access tokens. */
    public record Jwt(String secret, long expirySeconds) {
    }

    /** Frontend origins allowed to call the API, e.g. http://localhost:5173. */
    public record Cors(List<String> allowedOrigins) {
    }

    /** Local testing aid: log in with an email, without Google. Keep false for the demo. */
    public record DevLogin(boolean enabled) {
    }
}
