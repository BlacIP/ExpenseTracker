package com.expensetracker.api.service;

import com.expensetracker.api.dto.ExpenseRequest;
import com.expensetracker.api.dto.ExpenseUpdateRequest;
import com.expensetracker.api.exception.ResourceNotFoundException;
import com.expensetracker.api.model.CategorySummary;
import com.expensetracker.api.model.Expense;
import com.expensetracker.api.model.MonthlySummary;
import com.expensetracker.api.repository.ExpenseRepository;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Optional;

@Service
public class ExpenseService {

    private final ExpenseRepository expenseRepository;

    public ExpenseService(ExpenseRepository expenseRepository) {
        this.expenseRepository = expenseRepository;
    }

    public Expense createExpense(String userId, ExpenseRequest request) {
        validateRequest(request.getAmount(), request.getCategory(), request.getDate());
        Instant now = Instant.now();
        Expense expense = new Expense();
        expense.setUserId(userId);
        expense.setAmount(request.getAmount());
        expense.setCategory(request.getCategory().trim());
        expense.setNote(StringUtils.hasText(request.getNote()) ? request.getNote().trim() : null);
        expense.setDate(request.getDate());
        expense.setYearMonth(YearMonth.from(request.getDate()).toString());
        expense.setCreatedAt(now);
        expense.setUpdatedAt(now);
        return expenseRepository.insert(expense);
    }

    public List<Expense> findAllForUser(String userId) {
        return expenseRepository.findAllByUser(userId);
    }

    public Optional<Expense> findByIdForUser(String userId, String expenseId) {
        return expenseRepository.findByIdForUser(expenseId, userId);
    }

    public Expense updateExpense(String userId, String expenseId, ExpenseUpdateRequest request) {
        Expense existing = expenseRepository.findByIdForUser(expenseId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Expense not found"));

        if (request.getAmount() != null) {
            validateRequest(request.getAmount(), existing.getCategory(), existing.getDate());
            existing.setAmount(request.getAmount());
        }
        if (StringUtils.hasText(request.getCategory())) {
            existing.setCategory(request.getCategory().trim());
        }
        if (request.getNote() != null) {
            existing.setNote(StringUtils.hasText(request.getNote()) ? request.getNote().trim() : null);
        }
        if (request.getDate() != null) {
            existing.setDate(request.getDate());
            existing.setYearMonth(YearMonth.from(request.getDate()).toString());
        }
        existing.setUpdatedAt(Instant.now());
        return expenseRepository.update(existing);
    }

    public void deleteExpense(String userId, String expenseId) {
        boolean removed = expenseRepository.deleteById(expenseId, userId);
        if (!removed) {
            throw new ResourceNotFoundException("Expense not found");
        }
    }

    public List<CategorySummary> totalsByCategory(String userId) {
        return expenseRepository.totalsByCategory(userId);
    }

    public List<MonthlySummary> totalsByMonth(String userId) {
        return expenseRepository.totalsByMonth(userId);
    }

    private void validateRequest(BigDecimal amount, String category, LocalDate date) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero");
        }
        if (!StringUtils.hasText(category)) {
            throw new IllegalArgumentException("Category is required");
        }
        if (date == null) {
            throw new IllegalArgumentException("Date is required");
        }
    }
}
