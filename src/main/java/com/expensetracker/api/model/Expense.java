package com.expensetracker.api.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Objects;

public class Expense {
    private String id;
    private String userId;
    private BigDecimal amount;
    private String category;
    private String note;
    private LocalDate date;
    private String yearMonth;
    private Instant createdAt;
    private Instant updatedAt;

    public Expense(String id,
                   String userId,
                   BigDecimal amount,
                   String category,
                   String note,
                   LocalDate date,
                   String yearMonth,
                   Instant createdAt,
                   Instant updatedAt) {
        this.id = id;
        this.userId = userId;
        this.amount = amount;
        this.category = category;
        this.note = note;
        this.date = date;
        this.yearMonth = yearMonth;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public Expense() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public String getYearMonth() {
        return yearMonth;
    }

    public void setYearMonth(String yearMonth) {
        this.yearMonth = yearMonth;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Expense expense)) {
            return false;
        }
        return Objects.equals(id, expense.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}

