package com.expensetracker.service.report;
import com.expensetracker.model.Expense;
import java.util.List;
public interface Reportable {
    String buildReport(List<Expense> expenses);
}
