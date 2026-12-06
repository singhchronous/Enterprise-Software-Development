package com.academicerp.salary;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import com.academicerp.salary.entity.Employee;
import com.academicerp.salary.entity.EmployeeSalary;
import com.academicerp.salary.repository.EmployeeRepository;
import com.academicerp.salary.repository.EmployeeSalaryRepository;
import com.academicerp.salary.security.TokenService;

/**
 * Shared set-up for the integration tests: the whole application on an H2
 * database (see src/test/resources), called through MockMvc with real access
 * tokens issued by TokenService. Each test runs in a transaction that is
 * rolled back afterwards, so tests never affect each other.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public abstract class IntegrationTestBase {

    protected static final String ADMIN = "admin@test.com";
    protected static final String FACULTY = "faculty@test.com";
    protected static final String OTHER = "other@test.com";
    protected static final String NO_HISTORY = "nohistory@test.com";

    @Autowired
    protected MockMvc mvc;

    @Autowired
    protected TokenService tokenService;

    @Autowired
    protected EmployeeRepository employees;

    @Autowired
    protected EmployeeSalaryRepository salaries;

    /** A valid "Authorization: Bearer ..." value for the employee with this email. */
    protected String bearer(String email) {
        return "Bearer " + tokenService.issue(employee(email)).accessToken();
    }

    protected Employee employee(String email) {
        return employees.findByEmailIgnoreCase(email).orElseThrow();
    }

    protected Integer employeeId(String email) {
        return employee(email).getId();
    }

    /** Id of one employee's salary record for a month given as "YYYY-MM". */
    protected Integer salaryId(String email, String month) {
        return salaries.findByEmployee_IdOrderBySalaryMonthDesc(employeeId(email)).stream()
                .filter(s -> s.getSalaryMonth().toString().startsWith(month))
                .map(EmployeeSalary::getId)
                .findFirst().orElseThrow();
    }

    protected static String auth() {
        return HttpHeaders.AUTHORIZATION;
    }
}
