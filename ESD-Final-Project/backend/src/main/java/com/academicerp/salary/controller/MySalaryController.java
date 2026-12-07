package com.academicerp.salary.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.academicerp.salary.dto.SalaryResponse;
import com.academicerp.salary.dto.SalarySummaryResponse;
import com.academicerp.salary.service.SalaryService;

/**
 * Use case 3.5: the logged-in faculty member's own salary.
 * Which employee is always taken from the token, never from the URL.
 */
@RestController
@RequestMapping("/api/me")
public class MySalaryController {

    private final SalaryService salaryService;

    public MySalaryController(SalaryService salaryService) {
        this.salaryService = salaryService;
    }

    /** Current salary and totals. */
    @GetMapping("/salary-summary")
    public SalarySummaryResponse summary(@AuthenticationPrincipal Jwt jwt) {
        return salaryService.mySummary(jwt);
    }

    /** History of disbursements, newest first; ?year=2026 filters to one year. */
    @GetMapping("/salaries")
    public List<SalaryResponse> history(@AuthenticationPrincipal Jwt jwt,
                                        @RequestParam(required = false) Integer year) {
        return salaryService.myHistory(jwt, year);
    }

    /** The PDF salary slip of one month. */
    @GetMapping("/salaries/{id}/slip")
    public ResponseEntity<byte[]> slip(@AuthenticationPrincipal Jwt jwt, @PathVariable Integer id) {
        return SlipResponses.pdf(salaryService.mySlip(jwt, id));
    }
}
