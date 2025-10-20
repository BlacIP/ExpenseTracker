package com.expensetracker.api.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

public class ExpenseResponse {
    private String id;
    private BigDecimal amount;
    private String category;
    private String note;
    private LocalDate date;
    private String yearMonth;
    private Instant createdAt;
    private Instant updatedAt;

    public ExpenseResponse(String id,
                           BigDecimal amount,
                           String category,
                           String note,
                           LocalDate date,
                           String yearMonth,
                           Instant createdAt,
                           Instant updatedAt) {
        this.id = id;
        this.amount = amount;
        this.category = category;
        this.note = note;
        this.date = date;
        this.yearMonth = yearMonth;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public String getId() {
        return id;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getCategory() {
        return category;
    }

    public String getNote() {
        return note;
    }

    public LocalDate getDate() {
        return date;
    }

    public String getYearMonth() {
        return yearMonth;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}

