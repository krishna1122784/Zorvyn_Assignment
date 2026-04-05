package com.zorvyn.finance.controller;

import com.zorvyn.finance.entity.Role;
import com.zorvyn.finance.service.FinanceService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final FinanceService financeService;

    @GetMapping("/summary")
    public ResponseEntity<Map<String, Object>> getBasicSummary(
            @RequestHeader(value = "X-User-Role", required = false, defaultValue = "ADMIN") String roleHeader) {
        Role role = parseRole(roleHeader);
        return ResponseEntity.ok(financeService.getBasicSummary(role));
    }

    @GetMapping("/insights")
    public ResponseEntity<Map<String, Object>> getDetailedInsights(
            @RequestHeader(value = "X-User-Role", required = false, defaultValue = "ADMIN") String roleHeader) {
        Role role = parseRole(roleHeader);
        return ResponseEntity.ok(financeService.getDetailedSummary(role));
    }

    @GetMapping("/insights/range")
    public ResponseEntity<Map<String, Object>> getInsightsByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestHeader(value = "X-User-Role", required = false, defaultValue = "ADMIN") String roleHeader) {
        Role role = parseRole(roleHeader);
        return ResponseEntity.ok(financeService.getSummaryByDateRange(startDate, endDate, role));
    }

    private Role parseRole(String roleHeader) {
        try {
            return Role.valueOf(roleHeader.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid role: '" + roleHeader + "'. Allowed values: ADMIN, ANALYST, VIEWER");
        }
    }
}
