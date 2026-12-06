package com.academicerp.salary.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.academicerp.salary.dto.EmployeeResponse;
import com.academicerp.salary.entity.Employee;
import com.academicerp.salary.exception.ApiException;
import com.academicerp.salary.repository.EmployeeRepository;

@Service
public class EmployeeService {

    private final EmployeeRepository employees;

    public EmployeeService(EmployeeRepository employees) {
        this.employees = employees;
    }

    /**
     * The employee behind a verified access token. Identity always comes from
     * the token's "sub" (email), never from the request.
     */
    @Transactional(readOnly = true)
    public Employee currentEmployee(Jwt jwt) {
        return employees.findByEmailIgnoreCase(jwt.getSubject())
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED,
                        "Your employee account no longer exists. Please log in again."));
    }

    @Transactional(readOnly = true)
    public EmployeeResponse me(Jwt jwt) {
        return EmployeeResponse.from(currentEmployee(jwt));
    }

    /** Login lookup: the Google email must belong to a registered employee. */
    @Transactional(readOnly = true)
    public Employee requireByEmail(String email) {
        return employees.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ApiException(HttpStatus.FORBIDDEN,
                        "No employee account is registered for " + email
                                + ". Ask the accounts office to register you."));
    }

    @Transactional(readOnly = true)
    public Employee requireById(Integer employeeId) {
        return employees.findById(employeeId)
                .orElseThrow(() -> ApiException.notFound("Employee " + employeeId + " not found"));
    }

    @Transactional(readOnly = true)
    public EmployeeResponse get(Integer employeeId) {
        return EmployeeResponse.from(requireById(employeeId));
    }

    @Transactional(readOnly = true)
    public List<EmployeeResponse> search(String search) {
        String text = search == null ? "" : search.trim();
        return employees.search(text).stream().map(EmployeeResponse::from).toList();
    }
}
