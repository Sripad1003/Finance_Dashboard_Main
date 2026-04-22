package com.smart.finance.controller;

import com.smart.finance.dto.response.DashboardSummary;
import com.smart.finance.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Dashboard summary endpoints — accessible to ALL authenticated roles (VIEWER, ANALYST, ADMIN).
 *
 * Interview points:
 * - This is the "beyond CRUD" part — shows aggregation thinking
 * - Single endpoint returns all summary data — reduces frontend API calls
 * - All heavy computation (SUM, GROUP BY) happens in the database, not in Java
 */
@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/summary")
    public ResponseEntity<DashboardSummary> getSummary() {
        return ResponseEntity.ok(dashboardService.getSummary());
    }
}
