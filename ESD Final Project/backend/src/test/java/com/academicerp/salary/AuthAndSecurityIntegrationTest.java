package com.academicerp.salary;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

/**
 * Login, tokens, logout and role-based access (RBAC).
 */
class AuthAndSecurityIntegrationTest extends IntegrationTestBase {

    @Test
    void noTokenGives401AsApiError() throws Exception {
        mvc.perform(get("/api/me/salary-summary"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.message").value("Authentication required"))
                .andExpect(jsonPath("$.path").value("/api/me/salary-summary"));
    }

    @Test
    void forgedTokenGives401() throws Exception {
        mvc.perform(get("/api/users/me").header(auth(), "Bearer not.a.valid-token"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value(containsString("log in again")));
    }

    @Test
    void meReturnsTheLoggedInEmployeeAndRole() throws Exception {
        mvc.perform(get("/api/users/me").header(auth(), bearer(FACULTY)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(FACULTY))
                .andExpect(jsonPath("$.role").value("FACULTY"))
                .andExpect(jsonPath("$.department").value("Computer Science"));

        mvc.perform(get("/api/users/me").header(auth(), bearer(ADMIN)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("ADMIN"));
    }

    @Test
    void facultyCannotUseAdminApi() throws Exception {
        mvc.perform(get("/api/admin/employees").header(auth(), bearer(FACULTY)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.message").value("Access denied"));
    }

    @Test
    void adminCanUseAdminApi() throws Exception {
        mvc.perform(get("/api/admin/employees").header(auth(), bearer(ADMIN)))
                .andExpect(status().isOk());
    }

    @Test
    void logoutRevokesTheToken() throws Exception {
        String token = bearer(FACULTY);
        mvc.perform(post("/api/auth/logout").header(auth(), token))
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/users/me").header(auth(), token))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void logoutDoesNotRevokeOtherTokens() throws Exception {
        String first = bearer(FACULTY);
        String second = bearer(FACULTY);
        mvc.perform(post("/api/auth/logout").header(auth(), first)).andExpect(status().isNoContent());
        mvc.perform(get("/api/users/me").header(auth(), second)).andExpect(status().isOk());
    }

    @Test
    void invalidGoogleTokenGives401() throws Exception {
        mvc.perform(post("/api/auth/google").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"idToken\":\"not-a-google-token\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Invalid Google token"));
    }

    @Test
    void missingGoogleTokenGives400WithFieldError() throws Exception {
        mvc.perform(post("/api/auth/google").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.idToken").exists());
    }

    @Test
    void devLoginIsOffByDefault() throws Exception {
        mvc.perform(post("/api/auth/dev").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + FACULTY + "\"}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void unknownApiPathGives404ForLoggedInUser() throws Exception {
        mvc.perform(get("/api/does-not-exist").header(auth(), bearer(FACULTY)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void wrongMethodGives405WithAllowHeader() throws Exception {
        mvc.perform(delete("/api/users/me").header(auth(), bearer(FACULTY)))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(header().string("Allow", containsString("GET")));
    }

    @Test
    void corsPreflightAllowsTheFrontendOrigin() throws Exception {
        mvc.perform(options("/api/me/salaries")
                        .header("Origin", "http://localhost:5173")
                        .header("Access-Control-Request-Method", "GET")
                        .header("Access-Control-Request-Headers", "Authorization"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:5173"));
    }

    @Test
    void corsPreflightRejectsOtherOrigins() throws Exception {
        mvc.perform(options("/api/me/salaries")
                        .header("Origin", "http://evil.example.com")
                        .header("Access-Control-Request-Method", "GET"))
                .andExpect(status().isForbidden());
    }
}
