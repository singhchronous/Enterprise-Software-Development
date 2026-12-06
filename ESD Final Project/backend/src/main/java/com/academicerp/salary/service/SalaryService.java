package com.academicerp.salary.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.academicerp.salary.dto.EmployeeResponse;
import com.academicerp.salary.dto.SalaryRequest;
import com.academicerp.salary.dto.SalaryResponse;
import com.academicerp.salary.dto.SalarySummaryResponse;
import com.academicerp.salary.entity.Employee;
import com.academicerp.salary.entity.EmployeeSalary;
import com.academicerp.salary.exception.ApiException;
import com.academicerp.salary.repository.EmployeeSalaryRepository;
import com.academicerp.salary.util.Months;

/**
 * Salary history (use case 3.5) and the admin's salary management.
 */
@Service
public class SalaryService {

    /** Earliest year accepted by the history filter. */
    private static final int FIRST_YEAR = 2000;

    private final EmployeeSalaryRepository salaries;
    private final EmployeeService employeeService;
    private final SalarySlipService slipService;

    public SalaryService(EmployeeSalaryRepository salaries, EmployeeService employeeService,
                         SalarySlipService slipService) {
        this.salaries = salaries;
        this.employeeService = employeeService;
        this.slipService = slipService;
    }

    /** A rendered salary slip and the file name to download it as. */
    public record Slip(byte[] pdf, String fileName) {
    }

    // ------------------------------------------------------------------
    // Faculty: own salary
    // ------------------------------------------------------------------

    @Transactional(readOnly = true)
    public SalarySummaryResponse mySummary(Jwt jwt) {
        return summaryOf(employeeService.currentEmployee(jwt));
    }

    @Transactional(readOnly = true)
    public List<SalaryResponse> myHistory(Jwt jwt, Integer year) {
        return historyOf(employeeService.currentEmployee(jwt).getId(), year);
    }

    /** Only the owner's own record: another person's id answers 404, not 403, so ids are not revealed. */
    @Transactional(readOnly = true)
    public Slip mySlip(Jwt jwt, Integer salaryId) {
        Employee me = employeeService.currentEmployee(jwt);
        EmployeeSalary salary = salaries.findByIdAndEmployee_Id(salaryId, me.getId())
                .orElseThrow(() -> ApiException.notFound("Salary record " + salaryId + " not found"));
        return slipOf(salary);
    }

    // ------------------------------------------------------------------
    // Admin: any employee
    // ------------------------------------------------------------------

    @Transactional(readOnly = true)
    public SalarySummaryResponse summaryFor(Integer employeeId) {
        return summaryOf(employeeService.requireById(employeeId));
    }

    @Transactional(readOnly = true)
    public List<SalaryResponse> historyFor(Integer employeeId, Integer year) {
        employeeService.requireById(employeeId);
        return historyOf(employeeId, year);
    }

    @Transactional(readOnly = true)
    public Slip slipFor(Integer salaryId) {
        return slipOf(requireSalary(salaryId));
    }

    @Transactional
    public SalaryResponse create(Jwt jwt, Integer employeeId, SalaryRequest req) {
        Employee admin = employeeService.currentEmployee(jwt);
        Employee target = employeeService.requireById(employeeId);
        forbidOwnSalary(admin, target);

        YearMonth month = validate(req);
        if (salaries.existsByEmployee_IdAndSalaryMonth(target.getId(), month.atDay(1))) {
            throw duplicateMonth(month);
        }

        EmployeeSalary salary = new EmployeeSalary(target);
        applyRequest(salary, month, req);
        return SalaryResponse.from(salaries.save(salary));
    }

    @Transactional
    public SalaryResponse update(Jwt jwt, Integer salaryId, SalaryRequest req) {
        Employee admin = employeeService.currentEmployee(jwt);
        EmployeeSalary salary = requireSalary(salaryId);
        forbidOwnSalary(admin, salary.getEmployee());

        YearMonth month = validate(req);
        if (salaries.existsByEmployee_IdAndSalaryMonthAndIdNot(
                salary.getEmployee().getId(), month.atDay(1), salary.getId())) {
            throw duplicateMonth(month);
        }

        applyRequest(salary, month, req);
        return SalaryResponse.from(salaries.save(salary));
    }

    @Transactional
    public void delete(Jwt jwt, Integer salaryId) {
        Employee admin = employeeService.currentEmployee(jwt);
        EmployeeSalary salary = requireSalary(salaryId);
        forbidOwnSalary(admin, salary.getEmployee());
        salaries.delete(salary);
    }

    // ------------------------------------------------------------------
    // Helpers
    // ------------------------------------------------------------------

    private SalarySummaryResponse summaryOf(Employee employee) {
        List<EmployeeSalary> all = salaries.findByEmployee_IdOrderBySalaryMonthDesc(employee.getId());
        int currentYear = Months.current().getYear();

        BigDecimal paidThisYear = all.stream()
                .filter(s -> s.getPaymentDate().getYear() == currentYear)
                .map(EmployeeSalary::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal paidAllTime = all.stream()
                .map(EmployeeSalary::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        List<Integer> years = all.stream()
                .map(s -> s.getSalaryMonth().getYear())
                .distinct()
                .toList(); // already newest first

        SalaryResponse current = all.isEmpty() ? null : SalaryResponse.from(all.get(0));
        return new SalarySummaryResponse(EmployeeResponse.from(employee), current, currentYear,
                paidThisYear, paidAllTime, all.size(), years);
    }

    /** All months, or only one calendar year when year is given. */
    private List<SalaryResponse> historyOf(Integer employeeId, Integer year) {
        List<EmployeeSalary> rows;
        if (year == null) {
            rows = salaries.findByEmployee_IdOrderBySalaryMonthDesc(employeeId);
        } else {
            int maxYear = Months.current().getYear() + 1;
            if (year < FIRST_YEAR || year > maxYear) {
                throw ApiException.badField("year", "Year must be between " + FIRST_YEAR + " and " + maxYear);
            }
            rows = salaries.findByEmployee_IdAndSalaryMonthBetweenOrderBySalaryMonthDesc(
                    employeeId, LocalDate.of(year, 1, 1), LocalDate.of(year, 12, 1));
        }
        return rows.stream().map(SalaryResponse::from).toList();
    }

    private Slip slipOf(EmployeeSalary salary) {
        byte[] pdf = slipService.render(salary);
        String fileName = "salary-slip-" + YearMonth.from(salary.getSalaryMonth()) + ".pdf";
        return new Slip(pdf, fileName);
    }

    private EmployeeSalary requireSalary(Integer salaryId) {
        return salaries.findById(salaryId)
                .orElseThrow(() -> ApiException.notFound("Salary record " + salaryId + " not found"));
    }

    /** Like use case 4.4: an admin never changes their own pay. */
    private void forbidOwnSalary(Employee admin, Employee target) {
        if (admin.getId().equals(target.getId())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "You cannot record or change your own salary");
        }
    }

    /**
     * Rules that compare fields, checked after the annotations on SalaryRequest.
     * All problems are reported together, one per field.
     */
    private YearMonth validate(SalaryRequest req) {
        YearMonth month = YearMonth.parse(req.salaryMonth());
        Map<String, String> errors = new LinkedHashMap<>();

        if (month.isAfter(Months.current())) {
            errors.put("salaryMonth", "Salary month cannot be in the future");
        }
        if (req.paymentDate().isBefore(month.atDay(1))) {
            errors.put("paymentDate", "Payment date cannot be before the salary month starts");
        }
        BigDecimal gross = req.basicPay().add(req.allowances());
        if (req.deductions().compareTo(gross) > 0) {
            errors.put("deductions", "Deductions cannot exceed basic pay + allowances");
        }

        if (!errors.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Validation failed", errors);
        }
        return month;
    }

    private void applyRequest(EmployeeSalary salary, YearMonth month, SalaryRequest req) {
        salary.setPay(month.atDay(1), req.paymentDate(), req.basicPay(), req.allowances(),
                req.deductions(), req.description());
    }

    private ApiException duplicateMonth(YearMonth month) {
        return new ApiException(HttpStatus.CONFLICT,
                "Salary for " + Months.label(month) + " is already recorded for this employee");
    }
}
