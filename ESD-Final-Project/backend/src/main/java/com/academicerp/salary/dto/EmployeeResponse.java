package com.academicerp.salary.dto;

import com.academicerp.salary.entity.Employee;

/**
 * An employee as the API shows it (GET /api/users/me and the admin employee list).
 */
public record EmployeeResponse(
        Integer employeeId,
        String firstName,
        String lastName,
        String fullName,
        String email,
        String title,
        String department,
        String role,
        String photographPath) {

    /** Call inside a transaction: department is lazily loaded. */
    public static EmployeeResponse from(Employee e) {
        return new EmployeeResponse(
                e.getId(),
                e.getFirstName(),
                e.getLastName(),
                e.getFullName(),
                e.getEmail(),
                e.getTitle(),
                e.getDepartment() == null ? null : e.getDepartment().getName(),
                e.getRole().name(),
                e.getPhotographPath());
    }
}
