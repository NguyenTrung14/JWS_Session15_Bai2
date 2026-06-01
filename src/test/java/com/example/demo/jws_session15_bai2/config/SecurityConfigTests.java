package com.example.demo.jws_session15_bai2.config;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpStatus;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class SecurityConfigTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void authEndpointsArePublicAndDoNotRequireCsrfToken() throws Exception {
        assertNotSecurityDenied(mockMvc.perform(post("/api/auth/login"))
                .andReturn());

        assertNotSecurityDenied(mockMvc.perform(post("/api/auth/register"))
                .andReturn());
    }

    @Test
    void apiEndpointsRequireAuthentication() throws Exception {
        mockMvc.perform(get("/api/customers"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void unsafeApiMethodsReturnUnauthorizedInsteadOfCsrfForbidden() throws Exception {
        mockMvc.perform(post("/api/customers"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser
    void authenticatedApiRequestCanReachApplicationLayer() throws Exception {
        assertNotSecurityDenied(mockMvc.perform(get("/api/customers"))
                .andReturn());
    }

    private void assertNotSecurityDenied(MvcResult result) {
        int status = result.getResponse().getStatus();

        assertNotEquals(HttpStatus.UNAUTHORIZED.value(), status);
        assertNotEquals(HttpStatus.FORBIDDEN.value(), status);
    }
}
