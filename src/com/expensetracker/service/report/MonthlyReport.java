package com.expensetracker.service.report;
import com.expensetracker.model.Expense;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
public class MonthlyReport implements Reportable {
    private static final DateTimeFormatter MONTH_FORMAT = DateTimeFormatter.ofPattern("MMMM yyyy", Locale.US);
    @Override
    public String buildReport(List<Expense> expenses) {
        if (expenses.isEmpty()) {
            return "No expenses recorded.";
        }
        Map<YearMonth, List<Expense>> grouped = new HashMap<>();
        for (Expense expense : expenses) {
            YearMonth key = YearMonth.from(expense.getDate());
            grouped.computeIfAbsent(key, ignored -> new ArrayList<>()).add(expense);
        }
        List<YearMonth> months = new ArrayList<>(grouped.keySet());
        Collections.sort(months);
        StringBuilder builder = new StringBuilder();
        for (YearMonth month : months) {
            List<Expense> monthExpenses = grouped.get(month);
            double total = 0;
            for (Expense expense : monthExpenses) {
                total += expense.getAmount();
            }
            builder.append(String.format(Locale.US, "%s: %.2f (%d item%s)%n",
                    month.format(MONTH_FORMAT),
                    total,
                    monthExpenses.size(),
                    monthExpenses.size() == 1 ? "" : "s"));
        }
        return builder.toString();
    }
}
