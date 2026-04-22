package com.smart.finance.service;

import com.smart.finance.dto.request.RecordRequest;
import com.smart.finance.dto.response.RecordResponse;
import com.smart.finance.exception.BadRequestException;
import com.smart.finance.exception.ResourceNotFoundException;
import com.smart.finance.model.FinancialRecord;
import com.smart.finance.model.Role;
import com.smart.finance.model.TransactionType;
import com.smart.finance.model.User;
import com.smart.finance.repository.FinancialRecordRepository;
import com.smart.finance.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FinancialRecordServiceTest {

    @Mock
    private FinancialRecordRepository recordRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private FinancialRecordService recordService;

    private User testUser;
    private FinancialRecord testRecord;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1L);
        testUser.setUsername("admin");
        testUser.setRole(Role.ADMIN);

        testRecord = new FinancialRecord();
        testRecord.setId(1L);
        testRecord.setAmount(new BigDecimal("5000.00"));
        testRecord.setType(TransactionType.INCOME);
        testRecord.setCategory("Salary");
        testRecord.setDate(LocalDate.of(2024, 1, 15));
        testRecord.setDescription("January salary");
        testRecord.setCreatedBy(testUser);
        testRecord.setCreatedAt(LocalDateTime.now());

        // Set up SecurityContext so getCurrentUser() works
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("admin", null, Collections.emptyList()));
    }

    @Test
    @DisplayName("Should create financial record successfully")
    void createRecord_Success() {
        RecordRequest request = new RecordRequest(
                new BigDecimal("5000.00"), "INCOME", "Salary",
                LocalDate.of(2024, 1, 15), "January salary");

        when(userRepository.findByUsername("admin")).thenReturn(Optional.of(testUser));
        when(recordRepository.save(any(FinancialRecord.class))).thenReturn(testRecord);

        RecordResponse response = recordService.createRecord(request);

        assertNotNull(response);
        assertEquals(new BigDecimal("5000.00"), response.getAmount());
        assertEquals("INCOME", response.getType());
        assertEquals("Salary", response.getCategory());
    }

    @Test
    @DisplayName("Should throw exception for invalid transaction type")
    void createRecord_InvalidType() {
        RecordRequest request = new RecordRequest(
                new BigDecimal("100.00"), "INVALID", "Test",
                LocalDate.now(), "Test");

        assertThrows(BadRequestException.class, () -> recordService.createRecord(request));
    }

    @Test
    @DisplayName("Should get record by id")
    void getRecordById_Success() {
        when(recordRepository.findById(1L)).thenReturn(Optional.of(testRecord));

        RecordResponse response = recordService.getRecordById(1L);

        assertEquals(1L, response.getId());
        assertEquals("Salary", response.getCategory());
    }

    @Test
    @DisplayName("Should throw exception when record not found")
    void getRecordById_NotFound() {
        when(recordRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> recordService.getRecordById(99L));
    }

    @Test
    @DisplayName("Should update record successfully")
    void updateRecord_Success() {
        RecordRequest request = new RecordRequest(
                new BigDecimal("6000.00"), "INCOME", "Salary",
                LocalDate.of(2024, 2, 15), "Updated salary");

        when(recordRepository.findById(1L)).thenReturn(Optional.of(testRecord));
        when(recordRepository.save(any(FinancialRecord.class))).thenReturn(testRecord);

        RecordResponse response = recordService.updateRecord(1L, request);

        assertNotNull(response);
        verify(recordRepository).save(any(FinancialRecord.class));
    }

    @Test
    @DisplayName("Should delete record successfully")
    void deleteRecord_Success() {
        when(recordRepository.existsById(1L)).thenReturn(true);
        doNothing().when(recordRepository).deleteById(1L);

        recordService.deleteRecord(1L);

        verify(recordRepository).deleteById(1L);
    }

    @Test
    @DisplayName("Should throw exception when deleting non-existent record")
    void deleteRecord_NotFound() {
        when(recordRepository.existsById(99L)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () -> recordService.deleteRecord(99L));
    }
}
