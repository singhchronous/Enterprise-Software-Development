package com.academicerp.salary.dto;

import java.math.BigDecimal;
import java.util.List;

/**
 * Top of the salary page: who, current salary, and totals.
 *
 * @param currentSalary     the most recent disbursement (null if there is none yet)
 * @param paidThisYear      net pay disbursed in the current calendar year
 * @param paidAllTime       net pay disbursed over the whole history
 * @param disbursementCount number of disbursements on record
 * @param years             calendar years that have disbursements, newest first (for the filter)
 */
public record SalarySummaryResponse(
        EmployeeResponse employee,
        SalaryResponse currentSalary,
        int currentYear,
        BigDecimal paidThisYear,
        BigDecimal paidAllTime,
        int disbursementCount,
        List<Integer> years) {
}
