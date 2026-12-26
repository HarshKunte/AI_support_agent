package com.trustdesk.controller;

import com.trustdesk.config.SecurityConfig;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation
        .Autowired;

import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;

import org.springframework.context.annotation.Import;

import org.springframework.jdbc.core.JdbcTemplate;

import org.springframework.test.context.bean.override
        .mockito.MockitoBean;

import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;

import static org.springframework.test.web.servlet
        .request.MockMvcRequestBuilders.get;

import static org.springframework.test.web.servlet
        .result.MockMvcResultMatchers.*;

@WebMvcTest(
        controllers = HealthController.class,
        properties = {
                "trustdesk.security.api-token=test-token"
        }
)
@Import(SecurityConfig.class)
class HealthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private JdbcTemplate jdbcTemplate;

    @Test
    void shouldRejectUnauthenticatedRequest()
            throws Exception {

        mockMvc.perform(
                        get("/api/v1/health")
                )
                .andExpect(status().isUnauthorized())
                .andExpect(
                        jsonPath("$.code")
                                .value("UNAUTHORIZED")
                );
    }

    @Test
    void shouldRejectInvalidToken()
            throws Exception {

        mockMvc.perform(
                        get("/api/v1/health")
                                .header(
                                        "Authorization",
                                        "Bearer wrong-token"
                                )
                )
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldAllowValidToken()
            throws Exception {

        when(
                jdbcTemplate.queryForObject(
                        "SELECT 1",
                        Integer.class
                )
        ).thenReturn(1);

        mockMvc.perform(
                        get("/api/v1/health")
                                .header(
                                        "Authorization",
                                        "Bearer test-token"
                                )
                )
                .andExpect(status().isOk())
                .andExpect(
                        jsonPath("$.database")
                                .value("CONNECTED")
                )
                .andExpect(
                        jsonPath("$.authenticatedUser")
                                .value("demo-support-agent")
                );
    }
}
