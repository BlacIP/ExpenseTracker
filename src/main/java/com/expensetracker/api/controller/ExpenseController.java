package com.expensetracker.api.controller;

import com.expensetracker.api.config.OpenApiConfig;
import com.expensetracker.api.dto.ExpenseRequest;
import com.expensetracker.api.dto.ExpenseResponse;
import com.expensetracker.api.dto.ExpenseUpdateRequest;
import com.expensetracker.api.exception.ResourceNotFoundException;
import com.expensetracker.api.model.CategorySummary;
import com.expensetracker.api.model.Expense;
import com.expensetracker.api.model.MonthlySummary;
import com.expensetracker.api.security.AuthenticatedUser;
import com.expensetracker.api.service.ExpenseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/expenses")
@Tag(name = "Expenses", description = "Manage expenses for the authenticated user")
@SecurityRequirement(name = OpenApiConfig.SECURITY_SCHEME_NAME)
public class ExpenseController {

    private final ExpenseService expenseService;

    public ExpenseController(ExpenseService expenseService) {
        this.expenseService = expenseService;
    }

    @GetMapping
    @Operation(summary = "List all expenses for the current user")
    public ResponseEntity<List<ExpenseResponse>> listExpenses() {
        String userId = currentUserId();
        List<ExpenseResponse> expenses = expenseService.findAllForUser(userId)
                .stream()
                .map(this::toResponse)
                .toList();
        return ResponseEntity.ok(expenses);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a single expense by id")
    public ResponseEntity<ExpenseResponse> getExpense(@PathVariable String id) {
        String userId = currentUserId();
        Expense expense = expenseService.findByIdForUser(userId, id)
                .orElseThrow(() -> new ResourceNotFoundException("Expense not found"));
        return ResponseEntity.ok(toResponse(expense));
    }

    @PostMapping
    @Operation(summary = "Create a new expense")
    public ResponseEntity<ExpenseResponse> createExpense(@Valid @RequestBody ExpenseRequest request) {
        String userId = currentUserId();
        Expense expense = expenseService.createExpense(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(expense));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing expense")
    public ResponseEntity<ExpenseResponse> updateExpense(@PathVariable String id,
                                                         @Valid @RequestBody ExpenseUpdateRequest request) {
        String userId = currentUserId();
        Expense expense = expenseService.updateExpense(userId, id, request);
        return ResponseEntity.ok(toResponse(expense));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete an expense")
    public ResponseEntity<Void> deleteExpense(@PathVariable String id) {
        String userId = currentUserId();
        expenseService.deleteExpense(userId, id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/summary/categories")
    @Operation(summary = "Get totals grouped by category")
    public ResponseEntity<List<CategorySummary>> totalsByCategory() {
        String userId = currentUserId();
        return ResponseEntity.ok(expenseService.totalsByCategory(userId));
    }

    @GetMapping("/summary/months")
    @Operation(summary = "Get totals grouped by month")
    public ResponseEntity<List<MonthlySummary>> totalsByMonth() {
        String userId = currentUserId();
        return ResponseEntity.ok(expenseService.totalsByMonth(userId));
    }

    private ExpenseResponse toResponse(Expense expense) {
        return new ExpenseResponse(
                expense.getId(),
                expense.getAmount(),
                expense.getCategory(),
                expense.getNote(),
                expense.getDate(),
                expense.getYearMonth(),
                expense.getCreatedAt(),
                expense.getUpdatedAt()
        );
    }

    private String currentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof AuthenticatedUser principal)) {
            throw new IllegalStateException("No authenticated user in context");
        }
        return principal.getUserId();
    }
}
