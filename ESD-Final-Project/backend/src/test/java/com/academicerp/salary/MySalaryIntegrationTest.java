package com.academicerp.salary;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

/**
 * Use case 3.5 from the faculty side: own salary, history and slip download.
 */
class MySalaryIntegrationTest extends IntegrationTestBase {

    @Test
    void summaryShowsCurrentSalaryAndCount() throws Exception {
        mvc.perform(get("/api/me/salary-summary").header(auth(), bearer(FACULTY)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.employee.email").value(FACULTY))
                .andExpect(jsonPath("$.currentSalary.salaryMonth").value("2026-11"))
                .andExpect(jsonPath("$.currentSalary.monthLabel").value("November 2026"))
                .andExpect(jsonPath("$.currentSalary.grossPay").value(117000.0))
                .andExpect(jsonPath("$.currentSalary.netPay").value(107200.0))
                .andExpect(jsonPath("$.disbursementCount").value(12))
                .andExpect(jsonPath("$.years", hasSize(2)))
                .andExpect(jsonPath("$.years[0]").value(2026));
    }

    @Test
    void summaryOfEmployeeWithoutHistoryHasNoCurrentSalary() throws Exception {
        mvc.perform(get("/api/me/salary-summary").header(auth(), bearer(NO_HISTORY)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.currentSalary").doesNotExist())
                .andExpect(jsonPath("$.disbursementCount").value(0));
    }

    @Test
    void historyIsNewestFirst() throws Exception {
        mvc.perform(get("/api/me/salaries").header(auth(), bearer(FACULTY)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(12)))
                .andExpect(jsonPath("$[0].salaryMonth").value("2026-11"))
                .andExpect(jsonPath("$[11].salaryMonth").value("2025-12"));
    }

    @Test
    void historyCanBeFilteredByYear() throws Exception {
        mvc.perform(get("/api/me/salaries?year=2025").header(auth(), bearer(FACULTY)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].salaryMonth").value("2025-12"));
    }

    @Test
    void historyOnlyContainsOwnRecords() throws Exception {
        mvc.perform(get("/api/me/salaries").header(auth(), bearer(OTHER)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    void yearOutOfRangeGives400WithFieldError() throws Exception {
        mvc.perform(get("/api/me/salaries?year=1800").header(auth(), bearer(FACULTY)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.year").exists());
    }

    @Test
    void yearNotANumberGives400() throws Exception {
        mvc.perform(get("/api/me/salaries?year=abc").header(auth(), bearer(FACULTY)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Invalid value for 'year'"));
    }

    @Test
    void slipDownloadsAsPdf() throws Exception {
        Integer id = salaryId(FACULTY, "2026-11");
        byte[] pdf = mvc.perform(get("/api/me/salaries/" + id + "/slip").header(auth(), bearer(FACULTY)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_PDF))
                .andExpect(header().string("Content-Disposition", containsString("salary-slip-2026-11.pdf")))
                .andReturn().getResponse().getContentAsByteArray();
        assertThat(new String(pdf, 0, 5, StandardCharsets.US_ASCII)).isEqualTo("%PDF-");
    }

    @Test
    void slipOfAnotherEmployeeGives404() throws Exception {
        Integer othersRecord = salaryId(OTHER, "2026-11");
        mvc.perform(get("/api/me/salaries/" + othersRecord + "/slip").header(auth(), bearer(FACULTY)))
                .andExpect(status().isNotFound());
    }

    @Test
    void slipThatDoesNotExistGives404() throws Exception {
        mvc.perform(get("/api/me/salaries/999999/slip").header(auth(), bearer(FACULTY)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Salary record 999999 not found"));
    }
}
