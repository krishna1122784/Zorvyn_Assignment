package com.zorvyn.finance.controller;

import com.zorvyn.finance.entity.Role;
import com.zorvyn.finance.entity.User;
import com.zorvyn.finance.service.FinanceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final FinanceService financeService;

    @GetMapping
    public ResponseEntity<List<User>> getAllUsers(
            @RequestHeader(value = "X-User-Role", required = false, defaultValue = "ADMIN") String roleHeader) {
        Role role = parseRole(roleHeader);
        return ResponseEntity.ok(financeService.getAllUsers(role));
    }

    @GetMapping("/{id}")
    public ResponseEntity<User> getUserById(
            @PathVariable Long id,
            @RequestHeader(value = "X-User-Role", required = false, defaultValue = "ADMIN") String roleHeader) {
        Role role = parseRole(roleHeader);
        return ResponseEntity.ok(financeService.getUserById(id, role));
    }

    @PostMapping
    public ResponseEntity<User> createUser(
            @Valid @RequestBody User user,
            @RequestHeader(value = "X-User-Role", required = false, defaultValue = "ADMIN") String roleHeader) {
        Role callerRole = parseRole(roleHeader);
        User created = financeService.createUser(user, callerRole);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<User> updateUser(
            @PathVariable Long id,
            @Valid @RequestBody User user,
            @RequestHeader(value = "X-User-Role", required = false, defaultValue = "ADMIN") String roleHeader) {
        Role callerRole = parseRole(roleHeader);
        return ResponseEntity.ok(financeService.updateUser(id, user, callerRole));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(
            @PathVariable Long id,
            @RequestHeader(value = "X-User-Role", required = false, defaultValue = "ADMIN") String roleHeader) {
        Role callerRole = parseRole(roleHeader);
        financeService.deleteUser(id, callerRole);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/toggle-status")
    public ResponseEntity<Map<String, Object>> toggleUserStatus(
            @PathVariable Long id,
            @RequestHeader(value = "X-User-Role", required = false, defaultValue = "ADMIN") String roleHeader) {
        Role callerRole = parseRole(roleHeader);
        User updated = financeService.toggleUserStatus(id, callerRole);
        return ResponseEntity.ok(Map.of(
                "userId", updated.getId(),
                "username", updated.getUsername(),
                "status", updated.getStatus(),
                "message", "User status toggled successfully"
        ));
    }

    private Role parseRole(String roleHeader) {
        try {
            return Role.valueOf(roleHeader.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid role: '" + roleHeader + "'. Allowed values: ADMIN, ANALYST, VIEWER");
        }
    }
}
