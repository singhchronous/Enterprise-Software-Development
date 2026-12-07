package com.academicerp.salary;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.time.YearMonth;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;

import com.academicerp.salary.util.Months;

/**
 * Admin side: employee list and salary record create / update / delete,
 * with every validation and business rule.
 */
class AdminSalaryIntegrationTest extends IntegrationTestBase {

    private static String body(String month, LocalDate paid, String basic, String allowances, String deductions) {
        return """
                {"salaryMonth":"%s","paymentDate":"%s","basicPay":%s,"allowances":%s,"deductions":%s,
                 "description":"Monthly salary"}""".formatted(month, paid, basic, allowances, deductions);
    }

    private ResultActions create(String asEmail, String forEmail, String json) throws Exception {
        return mvc.perform(post("/api/admin/employees/" + employeeId(forEmail) + "/salaries")
                .header(auth(), bearer(asEmail))
                .contentType(MediaType.APPLICATION_JSON)
                .content(json));
    }

    private static String thisMonth() {
        return Months.current().toString();
    }

    private static LocalDate today() {
        return LocalDate.now(Months.ZONE);
    }

    // ---------- employees ----------

    @Test
    void listsAllEmployees() throws Exception {
        mvc.perform(get("/api/admin/employees").header(auth(), bearer(ADMIN)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(4)));
    }

    @Test
    void searchFiltersEmployees() throws Exception {
        mvc.perform(get("/api/admin/employees?search=other").header(auth(), bearer(ADMIN)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].email").value(OTHER));
        mvc.perform(get("/api/admin/employees?search=zzz").header(auth(), bearer(ADMIN)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void unknownEmployeeGives404() throws Exception {
        mvc.perform(get("/api/admin/employees/999999/salaries").header(auth(), bearer(ADMIN)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Employee 999999 not found"));
    }

    @Test
    void employeeIdNotANumberGives400() throws Exception {
        mvc.perform(get("/api/admin/employees/abc").header(auth(), bearer(ADMIN)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void adminSeesAnyEmployeesHistoryAndSlip() throws Exception {
        mvc.perform(get("/api/admin/employees/" + employeeId(FACULTY) + "/salaries").header(auth(), bearer(ADMIN)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(12)));
        mvc.perform(get("/api/admin/salaries/" + salaryId(FACULTY, "2026-10") + "/slip").header(auth(), bearer(ADMIN)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_PDF));
    }

    // ---------- create ----------

    @Test
    void createComputesNetPay() throws Exception {
        create(ADMIN, NO_HISTORY, body(thisMonth(), today(), "82000", "24600", "8900"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.salaryMonth").value(thisMonth()))
                .andExpect(jsonPath("$.grossPay").value(106600.0))
                .andExpect(jsonPath("$.netPay").value(97700.0));

        mvc.perform(get("/api/me/salaries").header(auth(), bearer(NO_HISTORY)))
                .andExpect(jsonPath("$", hasSize(1)));
    }

    @Test
    void duplicateMonthGives409() throws Exception {
        create(ADMIN, FACULTY, body("2026-11", LocalDate.of(2026, 11, 30), "90000", "27000", "9800"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Salary for November 2026 is already recorded for this employee"));
    }

    @Test
    void futureMonthGives400() throws Exception {
        String future = YearMonth.now(Months.ZONE).plusMonths(2).toString();
        create(ADMIN, OTHER, body(future, today(), "90000", "0", "0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.salaryMonth").value("Salary month cannot be in the future"));
    }

    @Test
    void paymentBeforeMonthStartGives400() throws Exception {
        LocalDate dayBefore = Months.current().atDay(1).minusDays(1);
        create(ADMIN, OTHER, body(thisMonth(), dayBefore, "90000", "0", "0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.paymentDate").exists());
    }

    @Test
    void paymentDateInFutureGives400() throws Exception {
        create(ADMIN, OTHER, body(thisMonth(), today().plusDays(40), "90000", "0", "0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.paymentDate").value("Payment date cannot be in the future"));
    }

    @Test
    void deductionsAboveGrossGive400() throws Exception {
        create(ADMIN, OTHER, body(thisMonth(), today(), "1000", "500", "2000"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.deductions").value("Deductions cannot exceed basic pay + allowances"));
    }

    @Test
    void missingFieldsGive400WithEveryFieldError() throws Exception {
        create(ADMIN, OTHER, "{}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.fieldErrors.salaryMonth").exists())
                .andExpect(jsonPath("$.fieldErrors.paymentDate").exists())
                .andExpect(jsonPath("$.fieldErrors.basicPay").exists())
                .andExpect(jsonPath("$.fieldErrors.allowances").exists())
                .andExpect(jsonPath("$.fieldErrors.deductions").exists());
    }

    @Test
    void badMonthFormatGives400() throws Exception {
        create(ADMIN, OTHER, body("2026-13", today(), "90000", "0", "0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.salaryMonth").value("Use the format YYYY-MM, e.g. 2026-11"));
    }

    @Test
    void negativeAmountGives400() throws Exception {
        create(ADMIN, OTHER, body(thisMonth(), today(), "90000", "-5", "0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.allowances").value("Allowances cannot be negative"));
    }

    @Test
    void moreThanTwoDecimalsGives400() throws Exception {
        create(ADMIN, OTHER, body(thisMonth(), today(), "90000.123", "0", "0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.basicPay").value("At most 2 decimal places"));
    }

    @Test
    void textInNumberFieldGives400() throws Exception {
        create(ADMIN, OTHER, body(thisMonth(), today(), "\"abc\"", "0", "0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.basicPay").value("Invalid value"));
    }

    @Test
    void brokenJsonGives400() throws Exception {
        create(ADMIN, OTHER, "{not json")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Request body is missing or is not valid JSON"));
    }

    @Test
    void wrongContentTypeGives415() throws Exception {
        mvc.perform(post("/api/admin/employees/" + employeeId(OTHER) + "/salaries")
                        .header(auth(), bearer(ADMIN))
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("hello"))
                .andExpect(status().isUnsupportedMediaType());
    }

    @Test
    void facultyCannotCreateSalary() throws Exception {
        create(FACULTY, OTHER, body(thisMonth(), today(), "90000", "0", "0"))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminCannotRecordOwnSalary() throws Exception {
        create(ADMIN, ADMIN, body(thisMonth(), today(), "60000", "0", "0"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value("You cannot record or change your own salary"));
    }

    // ---------- update ----------

    @Test
    void updateRecomputesNetPay() throws Exception {
        Integer id = salaryId(FACULTY, "2026-10");
        mvc.perform(put("/api/admin/salaries/" + id).header(auth(), bearer(ADMIN))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body("2026-10", LocalDate.of(2026, 10, 30), "90000", "37000", "9800")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.netPay").value(117200.0));
    }

    @Test
    void updateToAnExistingMonthGives409() throws Exception {
        Integer id = salaryId(FACULTY, "2026-10");
        mvc.perform(put("/api/admin/salaries/" + id).header(auth(), bearer(ADMIN))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body("2026-11", LocalDate.of(2026, 11, 30), "90000", "27000", "9800")))
                .andExpect(status().isConflict());
    }

    @Test
    void updateUnknownRecordGives404() throws Exception {
        mvc.perform(put("/api/admin/salaries/999999").header(auth(), bearer(ADMIN))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body("2026-10", LocalDate.of(2026, 10, 30), "90000", "0", "0")))
                .andExpect(status().isNotFound());
    }

    @Test
    void adminCannotUpdateOwnSalary() throws Exception {
        Integer own = salaryId(ADMIN, "2026-11");
        mvc.perform(put("/api/admin/salaries/" + own).header(auth(), bearer(ADMIN))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body("2026-11", LocalDate.of(2026, 11, 30), "99000", "0", "0")))
                .andExpect(status().isForbidden());
    }

    // ---------- delete ----------

    @Test
    void deleteRemovesTheRecord() throws Exception {
        Integer id = salaryId(FACULTY, "2026-10");
        mvc.perform(delete("/api/admin/salaries/" + id).header(auth(), bearer(ADMIN)))
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/admin/salaries/" + id + "/slip").header(auth(), bearer(ADMIN)))
                .andExpect(status().isNotFound());
        mvc.perform(get("/api/me/salaries").header(auth(), bearer(FACULTY)))
                .andExpect(jsonPath("$", hasSize(11)));
    }

    @Test
    void deleteUnknownRecordGives404() throws Exception {
        mvc.perform(delete("/api/admin/salaries/999999").header(auth(), bearer(ADMIN)))
                .andExpect(status().isNotFound());
    }

    @Test
    void adminCannotDeleteOwnSalary() throws Exception {
        Integer own = salaryId(ADMIN, "2026-11");
        mvc.perform(delete("/api/admin/salaries/" + own).header(auth(), bearer(ADMIN)))
                .andExpect(status().isForbidden());
    }
}
