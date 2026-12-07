package com.academicerp.salary.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.academicerp.salary.dto.EmployeeResponse;
import com.academicerp.salary.dto.SalaryRequest;
import com.academicerp.salary.dto.SalaryResponse;
import com.academicerp.salary.dto.SalarySummaryResponse;
import com.academicerp.salary.service.EmployeeService;
import com.academicerp.salary.service.SalaryService;

import jakarta.validation.Valid;

/**
 * Admin (accounts) side: browse employees and manage their salary records.
 * SecurityConfig allows /api/admin/** for ROLE_ADMIN only.
 */
@RestController
@RequestMapping("/api/admin")
public class AdminSalaryController {

    private final EmployeeService employeeService;
    private final SalaryService salaryService;

    public AdminSalaryController(EmployeeService employeeService, SalaryService salaryService) {
        this.employeeService = employeeService;
        this.salaryService = salaryService;
    }

    @GetMapping("/employees")
    public List<EmployeeResponse> employees(@RequestParam(required = false) String search) {
        return employeeService.search(search);
    }

    @GetMapping("/employees/{employeeId}")
    public EmployeeResponse employee(@PathVariable Integer employeeId) {
        return employeeService.get(employeeId);
    }

    @GetMapping("/employees/{employeeId}/salary-summary")
    public SalarySummaryResponse summary(@PathVariable Integer employeeId) {
        return salaryService.summaryFor(employeeId);
    }

    @GetMapping("/employees/{employeeId}/salaries")
    public List<SalaryResponse> history(@PathVariable Integer employeeId,
                                        @RequestParam(required = false) Integer year) {
        return salaryService.historyFor(employeeId, year);
    }

    /** Record a disbursement. 409 if that month is already recorded. */
    @PostMapping("/employees/{employeeId}/salaries")
    @ResponseStatus(HttpStatus.CREATED)
    public SalaryResponse create(@AuthenticationPrincipal Jwt jwt, @PathVariable Integer employeeId,
                                 @Valid @RequestBody SalaryRequest req) {
        return salaryService.create(jwt, employeeId, req);
    }

    @PutMapping("/salaries/{id}")
    public SalaryResponse update(@AuthenticationPrincipal Jwt jwt, @PathVariable Integer id,
                                 @Valid @RequestBody SalaryRequest req) {
        return salaryService.update(jwt, id, req);
    }

    @DeleteMapping("/salaries/{id}")
    public ResponseEntity<Void> delete(@AuthenticationPrincipal Jwt jwt, @PathVariable Integer id) {
        salaryService.delete(jwt, id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/salaries/{id}/slip")
    public ResponseEntity<byte[]> slip(@PathVariable Integer id) {
        return SlipResponses.pdf(salaryService.slipFor(id));
    }
}
