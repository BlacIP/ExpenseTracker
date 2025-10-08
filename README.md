# ExpenseTracker (No Build Tools)

## Run Locally
```
cd src
javac \
  com/expensetracker/model/Expense.java \
  com/expensetracker/service/ExpenseService.java \
  com/expensetracker/service/report/Reportable.java \
  com/expensetracker/service/report/CategoryReport.java \
  com/expensetracker/service/report/MonthlyReport.java \
  com/expensetracker/console/ExpenseTracker.java \
  com/expensetracker/console/ConsoleApp.java
java com.expensetracker.console.ConsoleApp
```

> Tip: `src/expenses.csv` ships with a header row you can populate and then import through the menu.

## Features Highlight
- Add expenses with amount, category, note, and automatic timestamp.
- View all expenses along with a running total.
- Generate totals by category (uses `HashMap<String, List<Expense>>` + the `Reportable` interface via `CategoryReport`).
- Generate monthly summaries (groups by `YearMonth` and implements `Reportable` in `MonthlyReport`).
- Import or export CSV files using Java NIO (`Files.newBufferedReader/newBufferedWriter`).

## Module Requirement Coverage
- **Core Java**: variables, expressions, conditionals, loops, methods, and classes appear throughout `ExpenseService` and `ExpenseTracker`.
- **Java Collections Framework**: `ArrayList`, `HashMap`, and computed aggregations for reports.
- **Interfaces**: `Reportable` with concrete implementations for category and monthly reporting.
- **File I/O**: CSV import/export helpers in `ExpenseService`.
