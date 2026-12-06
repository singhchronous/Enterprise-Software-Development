package com.academicerp.salary.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/**
 * Request and response bodies of /api/auth/**.
 */
public final class AuthDtos {

    private AuthDtos() {
    }

    /** POST /api/auth/google: the Google ID token from Google Identity Services. */
    public record GoogleLoginRequest(@NotBlank(message = "idToken is required") String idToken) {
    }

    /** POST /api/auth/dev (only when app.dev-login.enabled=true). */
    public record DevLoginRequest(
            @NotBlank(message = "Email is required")
            @Email(message = "Must be a valid email address")
            String email) {

        public DevLoginRequest {
            email = email == null ? null : email.trim().toLowerCase();
        }
    }

    /** The app's own access token, returned by every login endpoint. */
    public record TokenResponse(String accessToken, String tokenType, long expiresIn) {
    }
}
