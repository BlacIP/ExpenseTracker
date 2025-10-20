package com.expensetracker.api.model;

import java.math.BigDecimal;

public class MonthlySummary {
    private String yearMonth;
    private BigDecimal total;

    public MonthlySummary(String yearMonth, BigDecimal total) {
        this.yearMonth = yearMonth;
        this.total = total;
    }

    public MonthlySummary() {
    }

    public String getYearMonth() {
        return yearMonth;
    }

    public void setYearMonth(String yearMonth) {
        this.yearMonth = yearMonth;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public void setTotal(BigDecimal total) {
        this.total = total;
    }
}

