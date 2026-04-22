package com.smart.finance.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.smart.finance.dto.request.AuthRequest;
import com.smart.finance.dto.request.RecordRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Integration tests for Role-Based Access Control.
 * Tests that each role can only access what they should.
 *
 * Interview points:
 * - This is the MOST important test class — proves access control actually works
 * - We login as each role and verify allowed/denied operations
 * - Tests the full chain: JWT → Filter → SecurityConfig → Controller
 */
@SpringBootTest
@AutoConfigureMockMvc
class AccessControlTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private String adminToken;
    private String analystToken;
    private String viewerToken;

    @BeforeEach
    void setUp() throws Exception {
        adminToken = loginAndGetToken("admin", "admin123");
        analystToken = loginAndGetToken("analyst", "admin123");
        viewerToken = loginAndGetToken("viewer", "admin123");
    }

    private String loginAndGetToken(String username, String password) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new AuthRequest(username, password))))
                .andExpect(status().isOk())
                .andReturn();
        return "Bearer " + objectMapper.readTree(result.getResponse().getContentAsString()).get("token").asText();
    }

    // ===== Dashboard Access (All roles) =====

    @Test
    @DisplayName("ADMIN can access dashboard")
    void dashboard_Admin_Allowed() throws Exception {
        mockMvc.perform(get("/api/dashboard/summary")
                        .header("Authorization", adminToken))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("ANALYST can access dashboard")
    void dashboard_Analyst_Allowed() throws Exception {
        mockMvc.perform(get("/api/dashboard/summary")
                        .header("Authorization", analystToken))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("VIEWER can access dashboard")
    void dashboard_Viewer_Allowed() throws Exception {
        mockMvc.perform(get("/api/dashboard/summary")
                        .header("Authorization", viewerToken))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("Unauthenticated user cannot access dashboard")
    void dashboard_NoAuth_Denied() throws Exception {
        mockMvc.perform(get("/api/dashboard/summary"))
                .andExpect(status().isForbidden()); // Spring Security returns 403 by default for unauthenticated requests without a custom AuthenticationEntryPoint
    }

    // ===== Records Read Access (ANALYST + ADMIN only) =====

    @Test
    @DisplayName("ADMIN can read records")
    void readRecords_Admin_Allowed() throws Exception {
        mockMvc.perform(get("/api/records")
                        .header("Authorization", adminToken))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("ANALYST can read records")
    void readRecords_Analyst_Allowed() throws Exception {
        mockMvc.perform(get("/api/records")
                        .header("Authorization", analystToken))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("VIEWER cannot read records")
    void readRecords_Viewer_Denied() throws Exception {
        mockMvc.perform(get("/api/records")
                        .header("Authorization", viewerToken))
                .andExpect(status().isForbidden());
    }

    // ===== Records Write Access (ADMIN only) =====

    @Test
    @DisplayName("ADMIN can create records")
    void createRecord_Admin_Allowed() throws Exception {
        RecordRequest request = new RecordRequest(
                new BigDecimal("100.00"), "INCOME", "Test", LocalDate.now(), "Test record");

        mockMvc.perform(post("/api/records")
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());
    }

    @Test
    @DisplayName("ANALYST cannot create records")
    void createRecord_Analyst_Denied() throws Exception {
        RecordRequest request = new RecordRequest(
                new BigDecimal("100.00"), "INCOME", "Test", LocalDate.now(), "Test record");

        mockMvc.perform(post("/api/records")
                        .header("Authorization", analystToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("VIEWER cannot create records")
    void createRecord_Viewer_Denied() throws Exception {
        RecordRequest request = new RecordRequest(
                new BigDecimal("100.00"), "INCOME", "Test", LocalDate.now(), "Test record");

        mockMvc.perform(post("/api/records")
                        .header("Authorization", viewerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    // ===== User Management (ADMIN only) =====

    @Test
    @DisplayName("ADMIN can list users")
    void listUsers_Admin_Allowed() throws Exception {
        mockMvc.perform(get("/api/users")
                        .header("Authorization", adminToken))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("ANALYST cannot list users")
    void listUsers_Analyst_Denied() throws Exception {
        mockMvc.perform(get("/api/users")
                        .header("Authorization", analystToken))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("VIEWER cannot list users")
    void listUsers_Viewer_Denied() throws Exception {
        mockMvc.perform(get("/api/users")
                        .header("Authorization", viewerToken))
                .andExpect(status().isForbidden());
    }
}
