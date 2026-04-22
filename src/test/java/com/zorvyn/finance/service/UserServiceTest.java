package com.smart.finance.service;

import com.smart.finance.dto.request.RegisterRequest;
import com.smart.finance.dto.request.UserRequest;
import com.smart.finance.dto.response.UserResponse;
import com.smart.finance.exception.BadRequestException;
import com.smart.finance.exception.ResourceNotFoundException;
import com.smart.finance.model.Role;
import com.smart.finance.model.User;
import com.smart.finance.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * Unit tests for UserService.
 *
 * Interview points:
 * - @ExtendWith(MockitoExtension.class) enables Mockito annotations without Spring context (fast)
 * - @Mock creates a fake implementation of the dependency
 * - @InjectMocks creates the real service and injects the mocks into it
 * - We test: happy path, duplicate validation, not-found, role assignment
 */
@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1L);
        testUser.setUsername("testuser");
        testUser.setPassword("encoded_password");
        testUser.setEmail("test@smart.com");
        testUser.setFullName("Test User");
        testUser.setRole(Role.VIEWER);
        testUser.setActive(true);
        testUser.setCreatedAt(LocalDateTime.now());
    }

    @Test
    @DisplayName("Should create user successfully")
    void createUser_Success() {
        RegisterRequest request = new RegisterRequest("newuser", "password123", "new@smart.com", "New User");

        when(userRepository.existsByUsername("newuser")).thenReturn(false);
        when(userRepository.existsByEmail("new@smart.com")).thenReturn(false);
        when(passwordEncoder.encode("password123")).thenReturn("encoded_password");
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        UserResponse response = userService.createUser(request);

        assertNotNull(response);
        assertEquals("testuser", response.getUsername());
        verify(passwordEncoder).encode("password123");
        verify(userRepository).save(any(User.class));
    }

    @Test
    @DisplayName("Should throw exception when username already exists")
    void createUser_DuplicateUsername() {
        RegisterRequest request = new RegisterRequest("existing", "password123", "new@smart.com", "New User");
        when(userRepository.existsByUsername("existing")).thenReturn(true);

        assertThrows(BadRequestException.class, () -> userService.createUser(request));
        verify(userRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should throw exception when email already exists")
    void createUser_DuplicateEmail() {
        RegisterRequest request = new RegisterRequest("newuser", "password123", "existing@smart.com", "New User");
        when(userRepository.existsByUsername("newuser")).thenReturn(false);
        when(userRepository.existsByEmail("existing@smart.com")).thenReturn(true);

        assertThrows(BadRequestException.class, () -> userService.createUser(request));
    }

    @Test
    @DisplayName("Should return all users")
    void getAllUsers_Success() {
        User user2 = new User();
        user2.setId(2L);
        user2.setUsername("admin");
        user2.setEmail("admin@smart.com");
        user2.setRole(Role.ADMIN);
        user2.setActive(true);
        user2.setCreatedAt(LocalDateTime.now());

        when(userRepository.findAll()).thenReturn(Arrays.asList(testUser, user2));

        List<UserResponse> users = userService.getAllUsers();

        assertEquals(2, users.size());
    }

    @Test
    @DisplayName("Should return user by id")
    void getUserById_Success() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));

        UserResponse response = userService.getUserById(1L);

        assertEquals("testuser", response.getUsername());
    }

    @Test
    @DisplayName("Should throw exception when user not found")
    void getUserById_NotFound() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> userService.getUserById(99L));
    }

    @Test
    @DisplayName("Should update user role")
    void updateUser_ChangeRole() {
        UserRequest request = new UserRequest();
        request.setRole("ADMIN");

        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        userService.updateUser(1L, request);

        assertEquals(Role.ADMIN, testUser.getRole());
    }

    @Test
    @DisplayName("Should throw exception for invalid role")
    void updateUser_InvalidRole() {
        UserRequest request = new UserRequest();
        request.setRole("SUPERADMIN");

        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));

        assertThrows(BadRequestException.class, () -> userService.updateUser(1L, request));
    }

    @Test
    @DisplayName("Should deactivate user")
    void updateUser_Deactivate() {
        UserRequest request = new UserRequest();
        request.setActive(false);

        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        userService.updateUser(1L, request);

        assertFalse(testUser.isActive());
    }

    @Test
    @DisplayName("Should delete user")
    void deleteUser_Success() {
        when(userRepository.existsById(1L)).thenReturn(true);
        doNothing().when(userRepository).deleteById(1L);

        userService.deleteUser(1L);

        verify(userRepository).deleteById(1L);
    }

    @Test
    @DisplayName("Should throw exception when deleting non-existent user")
    void deleteUser_NotFound() {
        when(userRepository.existsById(99L)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () -> userService.deleteUser(99L));
    }
}
