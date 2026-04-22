package com.smart.finance.controller;

import com.smart.finance.dto.request.RecordRequest;
import com.smart.finance.dto.response.RecordResponse;
import com.smart.finance.model.TransactionType;
import com.smart.finance.service.FinancialRecordService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

/**
 * CRUD + filtering for financial records.
 *
 * Interview points:
 * - GET is open to ANALYST + ADMIN, POST/PUT/DELETE is ADMIN only (via SecurityConfig)
 * - @PageableDefault sets default page size — prevents clients from requesting 10M rows
 * - @RequestParam(required = false) makes filter parameters optional
 * - @DateTimeFormat tells Spring how to parse date strings from query params
 * - Pageable is auto-resolved by Spring from ?page=0&size=10&sort=date,desc
 */
@RestController
@RequestMapping("/api/records")
@RequiredArgsConstructor
public class FinancialRecordController {

    private final FinancialRecordService recordService;

    @GetMapping
    public ResponseEntity<Page<RecordResponse>> getRecords(
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @PageableDefault(size = 20, sort = "date") Pageable pageable) {

        TransactionType transactionType = null;
        if (type != null) {
            transactionType = TransactionType.valueOf(type.toUpperCase());
        }

        return ResponseEntity.ok(recordService.getRecords(transactionType, category, startDate, endDate, pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<RecordResponse> getRecordById(@PathVariable Long id) {
        return ResponseEntity.ok(recordService.getRecordById(id));
    }

    @PostMapping
    public ResponseEntity<RecordResponse> createRecord(@Valid @RequestBody RecordRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(recordService.createRecord(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<RecordResponse> updateRecord(@PathVariable Long id,
                                                        @Valid @RequestBody RecordRequest request) {
        return ResponseEntity.ok(recordService.updateRecord(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRecord(@PathVariable Long id) {
        recordService.deleteRecord(id);
        return ResponseEntity.noContent().build();
    }
}
