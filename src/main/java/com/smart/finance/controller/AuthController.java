package com.smart.finance.controller;

import com.smart.finance.dto.request.AuthRequest;
import com.smart.finance.dto.request.RegisterRequest;
import com.smart.finance.dto.response.AuthResponse;
import com.smart.finance.dto.response.UserResponse;
import com.smart.finance.model.User;
import com.smart.finance.repository.UserRepository;
import com.smart.finance.security.JwtUtil;
import com.smart.finance.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

/**
 * Handles authentication — login and registration.
 * These endpoints are PUBLIC (configured in SecurityConfig).
 *
 * Interview points:
 * - @RequiredArgsConstructor + final fields = Lombok generates constructor, Spring auto-wires
 * - AuthenticationManager.authenticate() delegates to CustomUserDetailsService
 *   and PasswordEncoder to verify credentials
 * - On success, we generate a JWT token and return it
 * - The client stores this token and sends it on every subsequent request
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final UserRepository userRepository;
    private final UserService userService;

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody AuthRequest request) {
        // This throws BadCredentialsException if invalid — caught by GlobalExceptionHandler
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));

        User user = userRepository.findByUsername(request.getUsername()).orElseThrow();
        String token = jwtUtil.generateToken(user.getUsername(), user.getRole().name());

        return ResponseEntity.ok(new AuthResponse(token, user.getUsername(), user.getRole().name()));
    }

    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(@Valid @RequestBody RegisterRequest request) {
        UserResponse user = userService.createUser(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(user);
    }
}
