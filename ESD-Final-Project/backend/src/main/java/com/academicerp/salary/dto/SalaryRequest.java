package com.academicerp.salary.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Body of POST /api/admin/employees/{id}/salaries and PUT /api/admin/salaries/{id}.
 * Net pay is not sent: the server computes basicPay + allowances - deductions.
 * Rules that compare fields (month vs payment date, deductions vs gross)
 * are checked in SalaryService.
 */
public record SalaryRequest(

        @NotBlank(message = "Salary month is required")
        @Pattern(regexp = "^\\d{4}-(0[1-9]|1[0-2])$", message = "Use the format YYYY-MM, e.g. 2026-11")
        String salaryMonth,

        @NotNull(message = "Payment date is required")
        @PastOrPresent(message = "Payment date cannot be in the future")
        LocalDate paymentDate,

        @NotNull(message = "Basic pay is required")
        @DecimalMin(value = "1.00", message = "Basic pay must be at least 1")
        @DecimalMax(value = "10000000.00", message = "Basic pay cannot exceed 1,00,00,000")
        @Digits(integer = 8, fraction = 2, message = "At most 2 decimal places")
        BigDecimal basicPay,

        @NotNull(message = "Allowances are required (use 0 for none)")
        @DecimalMin(value = "0.00", message = "Allowances cannot be negative")
        @DecimalMax(value = "10000000.00", message = "Allowances cannot exceed 1,00,00,000")
        @Digits(integer = 8, fraction = 2, message = "At most 2 decimal places")
        BigDecimal allowances,

        @NotNull(message = "Deductions are required (use 0 for none)")
        @DecimalMin(value = "0.00", message = "Deductions cannot be negative")
        @DecimalMax(value = "10000000.00", message = "Deductions cannot exceed 1,00,00,000")
        @Digits(integer = 8, fraction = 2, message = "At most 2 decimal places")
        BigDecimal deductions,

        @Size(max = 255, message = "At most 255 characters")
        String description) {

    public SalaryRequest {
        salaryMonth = salaryMonth == null ? null : salaryMonth.trim();
        description = description == null || description.isBlank() ? null : description.trim();
    }
}
