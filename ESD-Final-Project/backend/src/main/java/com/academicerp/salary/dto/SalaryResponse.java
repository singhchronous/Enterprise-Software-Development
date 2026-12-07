package com.academicerp.salary.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;

import com.academicerp.salary.entity.EmployeeSalary;
import com.academicerp.salary.util.Months;

/**
 * One salary disbursement as the API shows it.
 * salaryMonth is "YYYY-MM", e.g. "2026-11"; monthLabel is "November 2026".
 */
public record SalaryResponse(
        Integer id,
        String salaryMonth,
        String monthLabel,
        LocalDate paymentDate,
        BigDecimal basicPay,
        BigDecimal allowances,
        BigDecimal grossPay,
        BigDecimal deductions,
        BigDecimal netPay,
        String description) {

    public static SalaryResponse from(EmployeeSalary s) {
        YearMonth month = YearMonth.from(s.getSalaryMonth());
        return new SalaryResponse(
                s.getId(),
                month.toString(),
                Months.label(month),
                s.getPaymentDate(),
                s.getBasicPay(),
                s.getAllowances(),
                s.getGrossPay(),
                s.getDeductions(),
                s.getAmount(),
                s.getDescription());
    }
}
