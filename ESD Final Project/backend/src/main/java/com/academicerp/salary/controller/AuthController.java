package com.academicerp.salary.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.academicerp.salary.config.AppProperties;
import com.academicerp.salary.dto.AuthDtos.DevLoginRequest;
import com.academicerp.salary.dto.AuthDtos.GoogleLoginRequest;
import com.academicerp.salary.dto.AuthDtos.TokenResponse;
import com.academicerp.salary.entity.Employee;
import com.academicerp.salary.exception.ApiException;
import com.academicerp.salary.security.GoogleTokenVerifier;
import com.academicerp.salary.security.TokenDenylist;
import com.academicerp.salary.security.TokenService;
import com.academicerp.salary.service.EmployeeService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final GoogleTokenVerifier googleVerifier;
    private final EmployeeService employeeService;
    private final TokenService tokenService;
    private final TokenDenylist denylist;
    private final boolean devLoginEnabled;

    public AuthController(GoogleTokenVerifier googleVerifier, EmployeeService employeeService,
                          TokenService tokenService, TokenDenylist denylist, AppProperties props) {
        this.googleVerifier = googleVerifier;
        this.employeeService = employeeService;
        this.tokenService = tokenService;
        this.denylist = denylist;
        this.devLoginEnabled = props.devLogin() != null && props.devLogin().enabled();
    }

    /**
     * Google sign-in. The frontend sends Google's ID token; we verify it, look the
     * email up in employees (that table decides the role), and return OUR token.
     * 401 bad Google token, 403 email is not a registered employee.
     */
    @PostMapping("/google")
    public TokenResponse google(@Valid @RequestBody GoogleLoginRequest req) {
        String email = googleVerifier.verifyAndGetEmail(req.idToken());
        Employee employee = employeeService.requireByEmail(email);
        return tokenService.issue(employee);
    }

    /** Testing aid only, off unless app.dev-login.enabled=true; then it answers 404. */
    @PostMapping("/dev")
    public TokenResponse devLogin(@Valid @RequestBody DevLoginRequest req) {
        if (!devLoginEnabled) {
            throw ApiException.notFound("Not found");
        }
        return tokenService.issue(employeeService.requireByEmail(req.email()));
    }

    /** Revokes this token (by its jti). The same user's other tokens keep working. */
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@AuthenticationPrincipal Jwt jwt) {
        denylist.revoke(jwt.getId(), jwt.getExpiresAt());
        return ResponseEntity.noContent().build();
    }
}
