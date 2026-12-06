package com.academicerp.salary.security;

import java.time.Instant;
import java.util.UUID;

import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import com.academicerp.salary.config.AppProperties;
import com.academicerp.salary.dto.AuthDtos.TokenResponse;
import com.academicerp.salary.entity.Employee;

/**
 * Issues the app's own access token after a successful login.
 * Claims: sub (email), role, empId, jti, iat, exp.
 */
@Service
public class TokenService {

    public static final String ROLE_CLAIM = "role";
    public static final String EMPLOYEE_ID_CLAIM = "empId";

    private final JwtEncoder encoder;
    private final long expirySeconds;

    public TokenService(JwtEncoder encoder, AppProperties props) {
        this.encoder = encoder;
        this.expirySeconds = props.jwt().expirySeconds();
    }

    public TokenResponse issue(Employee employee) {
        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .subject(employee.getEmail())
                .claim(ROLE_CLAIM, employee.getRole().name())
                .claim(EMPLOYEE_ID_CLAIM, employee.getId())
                .id(UUID.randomUUID().toString())
                .issuedAt(now)
                .expiresAt(now.plusSeconds(expirySeconds))
                .build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        String token = encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
        return new TokenResponse(token, "Bearer", expirySeconds);
    }
}
