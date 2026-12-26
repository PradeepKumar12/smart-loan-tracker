package com.loantracker.config;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.jayway.jsonpath.JsonPath;

import jakarta.servlet.http.Cookie;

@SpringBootTest(properties = {
        "APP_USERNAME=test-admin",
        "APP_PASSWORD_HASH=$2a$10$E/hwY6HKVl58vulP5X7S7Om7EG4lz83Q98YFNApoDsLX4NGGwEnqG"
})
@AutoConfigureMockMvc
class SecurityConfigTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void healthIsPublic() throws Exception {
        mockMvc.perform(get("/api/health"))
                .andExpect(status().isOk());
    }

    @Test
    void protectedApiRejectsAnonymousRequest() throws Exception {
        mockMvc.perform(get("/api/loans"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void csrfEndpointIsPublicAndReturnsToken() throws Exception {
        mockMvc.perform(get("/api/auth/csrf"))
                .andExpect(status().isOk());
    }

    @Test
    void loginAndLogoutWorkWithCookieToken() throws Exception {
        MvcResult csrfResult = mockMvc.perform(get("/api/auth/csrf"))
                .andExpect(status().isOk())
                .andReturn();
        Cookie tokenCookie = csrfResult.getResponse().getCookie("XSRF-TOKEN");
        assertNotNull(tokenCookie);

        MvcResult loginResult = mockMvc.perform(post("/api/auth/login")
                        .cookie(tokenCookie)
                        .header("X-XSRF-TOKEN", tokenCookie.getValue())
                        .contentType("application/json")
                        .content("{\"username\":\"test-admin\",\"password\":\"test-password\"}"))
                .andExpect(status().isOk())
                .andReturn();

        MockHttpSession session = (MockHttpSession) loginResult.getRequest().getSession(false);
        assertNotNull(session);
        mockMvc.perform(get("/api/auth/me").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.authenticated").value(true));
        mockMvc.perform(post("/api/auth/logout")
                        .session(session)
                        .cookie(tokenCookie)
                        .header("X-XSRF-TOKEN", tokenCookie.getValue()))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/api/auth/me"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void loginAcceptsMaskedTokenFromCsrfResponse() throws Exception {
        MvcResult csrfResult = mockMvc.perform(get("/api/auth/csrf"))
                .andExpect(status().isOk())
                .andReturn();
        Cookie tokenCookie = csrfResult.getResponse().getCookie("XSRF-TOKEN");
        assertNotNull(tokenCookie);
        String maskedToken = JsonPath.read(csrfResult.getResponse().getContentAsString(), "$.csrfToken");

        mockMvc.perform(post("/api/auth/login")
                        .cookie(tokenCookie)
                        .header("X-XSRF-TOKEN", maskedToken)
                        .contentType("application/json")
                        .content("{\"username\":\"test-admin\",\"password\":\"test-password\"}"))
                .andExpect(status().isOk());
    }

    @Test
    void loginRejectsMissingOrInvalidCsrfToken() throws Exception {
        MvcResult csrfResult = mockMvc.perform(get("/api/auth/csrf"))
                .andReturn();
        Cookie tokenCookie = csrfResult.getResponse().getCookie("XSRF-TOKEN");
        assertNotNull(tokenCookie);

        mockMvc.perform(post("/api/auth/login")
                        .cookie(tokenCookie)
                        .contentType("application/json")
                        .content("{\"username\":\"test-admin\",\"password\":\"test-password\"}"))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/api/auth/login")
                        .cookie(tokenCookie)
                        .header("X-XSRF-TOKEN", "invalid")
                        .contentType("application/json")
                        .content("{\"username\":\"test-admin\",\"password\":\"test-password\"}"))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/api/auth/login")
                        .header("X-XSRF-TOKEN", tokenCookie.getValue())
                        .contentType("application/json")
                        .content("{\"username\":\"test-admin\",\"password\":\"test-password\"}"))
                .andExpect(status().isForbidden());
    }

}
