package com.zorvyn.finance.service;

import com.zorvyn.finance.entity.FinancialRecord;
import com.zorvyn.finance.entity.Role;
import com.zorvyn.finance.entity.User;
import com.zorvyn.finance.repository.RecordRepository;
import com.zorvyn.finance.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

@Service
@RequiredArgsConstructor
@Transactional
public class FinanceService {

    private final RecordRepository recordRepository;
    private final UserRepository userRepository;
    private final AccessControlService accessControlService;

    @Transactional(readOnly = true)
    public List<FinancialRecord> getAllRecords(Role callerRole) {
        accessControlService.requireReadAccess(callerRole);
        return recordRepository.findAll();
    }

    @Transactional(readOnly = true)
    public FinancialRecord getRecordById(Long id, Role callerRole) {
        accessControlService.requireReadAccess(callerRole);
        return recordRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Financial record not found with ID: " + id));
    }

    public FinancialRecord createRecord(FinancialRecord record, Role callerRole) {
        accessControlService.requireAdminAccess(callerRole);
        validateRecordType(record.getType());
        return recordRepository.save(record);
    }

    public FinancialRecord updateRecord(Long id, FinancialRecord updated, Role callerRole) {
        accessControlService.requireAdminAccess(callerRole);
        FinancialRecord existing = recordRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Financial record not found with ID: " + id));

        validateRecordType(updated.getType());

        existing.setAmount(updated.getAmount());
        existing.setType(updated.getType());
        existing.setCategory(updated.getCategory());
        existing.setDate(updated.getDate());
        existing.setDescription(updated.getDescription());

        return recordRepository.save(existing);
    }

    public void deleteRecord(Long id, Role callerRole) {
        accessControlService.requireAdminAccess(callerRole);
        if (!recordRepository.existsById(id)) {
            throw new EntityNotFoundException("Financial record not found with ID: " + id);
        }
        recordRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public List<FinancialRecord> filterByType(String type, Role callerRole) {
        accessControlService.requireReadAccess(callerRole);
        validateRecordType(type);
        return recordRepository.findByType(type.toUpperCase());
    }

    @Transactional(readOnly = true)
    public List<FinancialRecord> filterByCategory(String category, Role callerRole) {
        accessControlService.requireReadAccess(callerRole);
        return recordRepository.findByCategoryIgnoreCase(category);
    }

    @Transactional(readOnly = true)
    public List<FinancialRecord> filterByDateRange(LocalDate startDate, LocalDate endDate, Role callerRole) {
        accessControlService.requireReadAccess(callerRole);
        if (startDate != null && endDate != null && startDate.isAfter(endDate)) {
            throw new IllegalArgumentException("startDate must not be after endDate");
        }
        if (startDate != null && endDate != null) {
            return recordRepository.findByDateBetween(startDate, endDate);
        } else if (startDate != null) {
            return recordRepository.findByDateGreaterThanEqual(startDate);
        } else if (endDate != null) {
            return recordRepository.findByDateLessThanEqual(endDate);
        }
        return recordRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<FinancialRecord> filterByTypeAndCategory(String type, String category, Role callerRole) {
        accessControlService.requireReadAccess(callerRole);
        validateRecordType(type);
        return recordRepository.findByTypeAndCategoryIgnoreCase(type.toUpperCase(), category);
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getBasicSummary(Role callerRole) {
        accessControlService.requireReadAccess(callerRole);

        BigDecimal totalIncome = recordRepository.calculateTotalIncome();
        BigDecimal totalExpenses = recordRepository.calculateTotalExpenses();
        BigDecimal netBalance = totalIncome.subtract(totalExpenses);

        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("totalIncome", totalIncome);
        summary.put("totalExpenses", totalExpenses);
        summary.put("netBalance", netBalance);
        summary.put("balanceStatus", netBalance.compareTo(BigDecimal.ZERO) >= 0 ? "SURPLUS" : "DEFICIT");
        return summary;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getDetailedSummary(Role callerRole) {
        accessControlService.requireAnalystAccess(callerRole);

        Map<String, Object> summary = new LinkedHashMap<>(getBasicSummary(callerRole));

        Map<String, BigDecimal> categoryTotals = new LinkedHashMap<>();
        recordRepository.calculateCategoryWiseTotals()
                .forEach(row -> categoryTotals.put((String) row[0], (BigDecimal) row[1]));

        Map<String, BigDecimal> incomeByCategory = new LinkedHashMap<>();
        recordRepository.calculateCategoryWiseTotalsByType("INCOME")
                .forEach(row -> incomeByCategory.put((String) row[0], (BigDecimal) row[1]));

        Map<String, BigDecimal> expensesByCategory = new LinkedHashMap<>();
        recordRepository.calculateCategoryWiseTotalsByType("EXPENSE")
                .forEach(row -> expensesByCategory.put((String) row[0], (BigDecimal) row[1]));

        summary.put("categoryWiseTotals", categoryTotals);
        summary.put("incomeByCategory", incomeByCategory);
        summary.put("expensesByCategory", expensesByCategory);
        summary.put("totalCategories", categoryTotals.size());
        return summary;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getSummaryByDateRange(LocalDate startDate, LocalDate endDate, Role callerRole) {
        accessControlService.requireAnalystAccess(callerRole);

        if (startDate.isAfter(endDate)) {
            throw new IllegalArgumentException("startDate must not be after endDate");
        }

        BigDecimal income = recordRepository.calculateTotalIncomeByDateRange(startDate, endDate);
        BigDecimal expenses = recordRepository.calculateTotalExpensesByDateRange(startDate, endDate);
        BigDecimal netBalance = income.subtract(expenses);

        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("period", Map.of("from", startDate.toString(), "to", endDate.toString()));
        summary.put("totalIncome", income);
        summary.put("totalExpenses", expenses);
        summary.put("netBalance", netBalance);
        summary.put("balanceStatus", netBalance.compareTo(BigDecimal.ZERO) >= 0 ? "SURPLUS" : "DEFICIT");
        return summary;
    }

    @Transactional(readOnly = true)
    public List<User> getAllUsers(Role callerRole) {
        accessControlService.requireAdminAccess(callerRole);
        return userRepository.findAll();
    }

    @Transactional(readOnly = true)
    public User getUserById(Long id, Role callerRole) {
        accessControlService.requireAdminAccess(callerRole);
        return userRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("User not found with ID: " + id));
    }

    public User createUser(User user, Role callerRole) {
        accessControlService.requireAdminAccess(callerRole);
        if (userRepository.existsByUsername(user.getUsername())) {
            throw new IllegalArgumentException("Username already exists: " + user.getUsername());
        }
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new IllegalArgumentException("Email already registered: " + user.getEmail());
        }
        return userRepository.save(user);
    }

    public User updateUser(Long id, User updated, Role callerRole) {
        accessControlService.requireAdminAccess(callerRole);
        User existing = userRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("User not found with ID: " + id));

        if (!existing.getUsername().equals(updated.getUsername())
                && userRepository.existsByUsername(updated.getUsername())) {
            throw new IllegalArgumentException("Username already exists: " + updated.getUsername());
        }
        if (!existing.getEmail().equals(updated.getEmail())
                && userRepository.existsByEmail(updated.getEmail())) {
            throw new IllegalArgumentException("Email already registered: " + updated.getEmail());
        }

        existing.setUsername(updated.getUsername());
        existing.setEmail(updated.getEmail());
        existing.setRole(updated.getRole());
        existing.setStatus(updated.getStatus());

        return userRepository.save(existing);
    }

    public void deleteUser(Long id, Role callerRole) {
        accessControlService.requireAdminAccess(callerRole);
        if (!userRepository.existsById(id)) {
            throw new EntityNotFoundException("User not found with ID: " + id);
        }
        userRepository.deleteById(id);
    }

    public User toggleUserStatus(Long id, Role callerRole) {
        accessControlService.requireAdminAccess(callerRole);
        User user = userRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("User not found with ID: " + id));
        user.setStatus("ACTIVE".equals(user.getStatus()) ? "INACTIVE" : "ACTIVE");
        return userRepository.save(user);
    }

    private void validateRecordType(String type) {
        if (!"INCOME".equalsIgnoreCase(type) && !"EXPENSE".equalsIgnoreCase(type)) {
            throw new IllegalArgumentException("Invalid type. Allowed values: INCOME, EXPENSE");
        }
    }
}
