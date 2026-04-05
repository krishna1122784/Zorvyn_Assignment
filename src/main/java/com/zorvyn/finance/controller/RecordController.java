package com.zorvyn.finance.controller;

import com.zorvyn.finance.entity.FinancialRecord;
import com.zorvyn.finance.entity.Role;
import com.zorvyn.finance.service.FinanceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/records")
@RequiredArgsConstructor
public class RecordController {

    private final FinanceService financeService;

    @GetMapping
    public ResponseEntity<List<FinancialRecord>> getAllRecords(
            @RequestHeader(value = "X-User-Role", required = false, defaultValue = "ADMIN") String roleHeader) {
        Role role = parseRole(roleHeader);
        return ResponseEntity.ok(financeService.getAllRecords(role));
    }

    @GetMapping("/{id}")
    public ResponseEntity<FinancialRecord> getRecordById(
            @PathVariable Long id,
            @RequestHeader(value = "X-User-Role", required = false, defaultValue = "ADMIN") String roleHeader) {
        Role role = parseRole(roleHeader);
        return ResponseEntity.ok(financeService.getRecordById(id, role));
    }

    @PostMapping
    public ResponseEntity<FinancialRecord> createRecord(
            @Valid @RequestBody FinancialRecord record,
            @RequestHeader(value = "X-User-Role", required = false, defaultValue = "ADMIN") String roleHeader) {
        Role role = parseRole(roleHeader);
        FinancialRecord created = financeService.createRecord(record, role);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<FinancialRecord> updateRecord(
            @PathVariable Long id,
            @Valid @RequestBody FinancialRecord record,
            @RequestHeader(value = "X-User-Role", required = false, defaultValue = "ADMIN") String roleHeader) {
        Role role = parseRole(roleHeader);
        return ResponseEntity.ok(financeService.updateRecord(id, record, role));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRecord(
            @PathVariable Long id,
            @RequestHeader(value = "X-User-Role", required = false, defaultValue = "ADMIN") String roleHeader) {
        Role role = parseRole(roleHeader);
        financeService.deleteRecord(id, role);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/filter/type")
    public ResponseEntity<List<FinancialRecord>> filterByType(
            @RequestParam String type,
            @RequestHeader(value = "X-User-Role", required = false, defaultValue = "ADMIN") String roleHeader) {
        Role role = parseRole(roleHeader);
        return ResponseEntity.ok(financeService.filterByType(type, role));
    }

    @GetMapping("/filter/category")
    public ResponseEntity<List<FinancialRecord>> filterByCategory(
            @RequestParam String category,
            @RequestHeader(value = "X-User-Role", required = false, defaultValue = "ADMIN") String roleHeader) {
        Role role = parseRole(roleHeader);
        return ResponseEntity.ok(financeService.filterByCategory(category, role));
    }

    @GetMapping("/filter/date")
    public ResponseEntity<List<FinancialRecord>> filterByDateRange(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestHeader(value = "X-User-Role", required = false, defaultValue = "ADMIN") String roleHeader) {
        Role role = parseRole(roleHeader);
        return ResponseEntity.ok(financeService.filterByDateRange(startDate, endDate, role));
    }

    @GetMapping("/filter")
    public ResponseEntity<List<FinancialRecord>> filterByTypeAndCategory(
            @RequestParam String type,
            @RequestParam String category,
            @RequestHeader(value = "X-User-Role", required = false, defaultValue = "ADMIN") String roleHeader) {
        Role role = parseRole(roleHeader);
        return ResponseEntity.ok(financeService.filterByTypeAndCategory(type, category, role));
    }

    private Role parseRole(String roleHeader) {
        try {
            return Role.valueOf(roleHeader.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid role: '" + roleHeader + "'. Allowed values: ADMIN, ANALYST, VIEWER");
        }
    }
}
