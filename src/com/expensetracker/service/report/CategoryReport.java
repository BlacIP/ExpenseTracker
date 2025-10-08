package com.expensetracker.service.report;
import com.expensetracker.model.Expense;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
public class CategoryReport implements Reportable {
    @Override
    public String buildReport(List<Expense> expenses) {
        if (expenses.isEmpty()) {
            return "No expenses recorded.";
        }
        Map<String, List<Expense>> grouped = new HashMap<>();
        for (Expense expense : expenses) {
            grouped.computeIfAbsent(expense.getCategory(), key -> new ArrayList<>()).add(expense);
        }
        List<String> categories = new ArrayList<>(grouped.keySet());
        Collections.sort(categories, String.CASE_INSENSITIVE_ORDER);
        StringBuilder builder = new StringBuilder();
        for (String category : categories) {
            List<Expense> categoryExpenses = grouped.get(category);
            double total = 0;
            for (Expense expense : categoryExpenses) {
                total += expense.getAmount();
            }
            builder.append(String.format(Locale.US, "%s: %.2f (%d item%s)%n",
                    category,
                    total,
                    categoryExpenses.size(),
                    categoryExpenses.size() == 1 ? "" : "s"));
        }
        return builder.toString();
    }
}
