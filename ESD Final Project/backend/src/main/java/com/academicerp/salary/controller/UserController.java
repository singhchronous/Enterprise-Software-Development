package com.academicerp.salary.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.academicerp.salary.dto.EmployeeResponse;
import com.academicerp.salary.service.EmployeeService;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final EmployeeService employeeService;

    public UserController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    /** The logged-in employee, including role. The frontend calls it right after login. */
    @GetMapping("/me")
    public EmployeeResponse me(@AuthenticationPrincipal Jwt jwt) {
        return employeeService.me(jwt);
    }
}
