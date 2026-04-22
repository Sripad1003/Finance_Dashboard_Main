package com.smart.finance.service;

import com.smart.finance.dto.request.RecordRequest;
import com.smart.finance.dto.response.RecordResponse;
import com.smart.finance.exception.BadRequestException;
import com.smart.finance.exception.ResourceNotFoundException;
import com.smart.finance.model.FinancialRecord;
import com.smart.finance.model.TransactionType;
import com.smart.finance.model.User;
import com.smart.finance.repository.FinancialRecordRepository;
import com.smart.finance.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Business logic for financial records CRUD + filtering.
 *
 * Interview points:
 * - SecurityContextHolder.getContext().getAuthentication() gives us the current user
 *   (set by JwtAuthenticationFilter earlier in the request lifecycle)
 * - Page<T> provides pagination metadata: totalElements, totalPages, hasNext, etc.
 * - We validate the TransactionType enum manually because it comes as a String from JSON
 */
@Service
@Transactional
@RequiredArgsConstructor
public class FinancialRecordService {

    private final FinancialRecordRepository recordRepository;
    private final UserRepository userRepository;

    public RecordResponse createRecord(RecordRequest request) {
        FinancialRecord record = new FinancialRecord();
        record.setAmount(request.getAmount());
        record.setType(parseType(request.getType()));
        record.setCategory(request.getCategory());
        record.setDate(request.getDate());
        record.setDescription(request.getDescription());
        record.setCreatedBy(getCurrentUser());

        return toResponse(recordRepository.save(record));
    }

    @Transactional(readOnly = true)
    public Page<RecordResponse> getRecords(TransactionType type, String category,
                                            java.time.LocalDate startDate, java.time.LocalDate endDate,
                                            Pageable pageable) {
        return recordRepository.findWithFilters(type, category, startDate, endDate, pageable)
                .map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public RecordResponse getRecordById(Long id) {
        return toResponse(findRecordOrThrow(id));
    }

    public RecordResponse updateRecord(Long id, RecordRequest request) {
        FinancialRecord record = findRecordOrThrow(id);

        record.setAmount(request.getAmount());
        record.setType(parseType(request.getType()));
        record.setCategory(request.getCategory());
        record.setDate(request.getDate());
        record.setDescription(request.getDescription());

        return toResponse(recordRepository.save(record));
    }

    public void deleteRecord(Long id) {
        if (!recordRepository.existsById(id)) {
            throw new ResourceNotFoundException("Financial record not found with id: " + id);
        }
        recordRepository.deleteById(id);
    }

    private FinancialRecord findRecordOrThrow(Long id) {
        return recordRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Financial record not found with id: " + id));
    }

    private User getCurrentUser() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Current user not found"));
    }

    private TransactionType parseType(String type) {
        try {
            return TransactionType.valueOf(type.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("Invalid transaction type: " + type + ". Must be INCOME or EXPENSE");
        }
    }

    private RecordResponse toResponse(FinancialRecord record) {
        RecordResponse response = new RecordResponse();
        response.setId(record.getId());
        response.setAmount(record.getAmount());
        response.setType(record.getType().name());
        response.setCategory(record.getCategory());
        response.setDate(record.getDate());
        response.setDescription(record.getDescription());
        response.setCreatedBy(record.getCreatedBy().getUsername());
        response.setCreatedAt(record.getCreatedAt());
        return response;
    }
}
