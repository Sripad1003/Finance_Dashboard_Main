package com.smart.finance.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.smart.finance.dto.request.AuthRequest;
import com.smart.finance.dto.request.RegisterRequest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for AuthController.
 *
 * Interview points:
 * - @SpringBootTest boots the FULL application context (real DB, real security)
 * - @AutoConfigureMockMvc gives us MockMvc to simulate HTTP requests without a real server
 * - These tests hit the actual database (H2) — testing the full request lifecycle
 * - We test: successful login, failed login, registration, duplicate registration, validation
 */
@SpringBootTest
@AutoConfigureMockMvc
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("Should login with valid credentials and return JWT")
    void login_Success() throws Exception {
        AuthRequest request = new AuthRequest("admin", "admin123");

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.username").value("admin"))
                .andExpect(jsonPath("$.role").value("ADMIN"));
    }

    @Test
    @DisplayName("Should return 401 for invalid credentials")
    void login_InvalidCredentials() throws Exception {
        AuthRequest request = new AuthRequest("admin", "wrongpassword");

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Should register new user successfully")
    void register_Success() throws Exception {
        RegisterRequest request = new RegisterRequest("newuser", "password123", "newuser@smart.com", "New User");

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.username").value("newuser"))
                .andExpect(jsonPath("$.role").value("VIEWER")); // Default role
    }

    @Test
    @DisplayName("Should return 400 for duplicate username")
    void register_DuplicateUsername() throws Exception {
        RegisterRequest request = new RegisterRequest("admin", "password123", "another@smart.com", "Another");

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should return 400 for invalid email format")
    void register_InvalidEmail() throws Exception {
        RegisterRequest request = new RegisterRequest("validuser", "password123", "not-an-email", "Test");

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.email").exists());
    }

    @Test
    @DisplayName("Should return 400 when username is blank")
    void register_BlankUsername() throws Exception {
        RegisterRequest request = new RegisterRequest("", "password123", "test@smart.com", "Test");

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.username").exists());
    }
}
