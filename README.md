# Overview

ExpenseTracker is a console-based budgeting tool that I built to deepen my everyday Java skills. It focuses on clean object-oriented design, consistent data handling, and a straightforward user experience that mirrors what a lightweight personal finance assistant should feel like.

The application lets a user log expenses, review them in detail, generate category and monthly summaries, and move data in and out through CSV files. Core Java collections and file APIs are used directly so that every piece of behavior reinforces the fundamentals of the language.

My goal in writing this software was to practice translating real-world requirements into an extensible Java architecture. I wanted to get hands-on with the Java Collections Framework, interface-driven design, and Java NIO file I/O while creating a tool that could serve as the foundation for richer budgeting experiments.

[Software Demo Video](http://youtube.link.goes.here)

# Development Environment

- macOS with VS Code and the built-in terminal for compiling/running.
- Java 17 (no build tools) so all compilation happens via `javac` and `java` in the `src` directory.
- Pure Java standard library: `ArrayList`, `HashMap`, `YearMonth`, `Files`, and related utility classes—no external dependencies.

# Run Locally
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

# Features Highlight
- Add expenses with amount, category, note, and automatic timestamp.
- View all expenses along with a running total.
- Generate totals by category (uses `HashMap<String, List<Expense>>` + the `Reportable` interface via `CategoryReport`).
- Generate monthly summaries (groups by `YearMonth` and implements `Reportable` in `MonthlyReport`).
- Import or export CSV files using Java NIO (`Files.newBufferedReader/newBufferedWriter`).

# Module Requirement Coverage
- **Core Java**: variables, expressions, conditionals, loops, methods, and classes appear throughout `ExpenseService` and `ExpenseTracker`.
- **Java Collections Framework**: `ArrayList`, `HashMap`, and computed aggregations for reports.
- **Interfaces**: `Reportable` with concrete implementations for category and monthly reporting.
- **File I/O**: CSV import/export helpers in `ExpenseService`.

# Useful Websites

- [Oracle Java Tutorials](https://docs.oracle.com/javase/tutorial/)
- [Baeldung – Working with Files in Java](https://www.baeldung.com/java-read-lines-large-file)
- [Stack Overflow – CLI input patterns with Scanner](https://stackoverflow.com/questions/3059333/)

# Future Work

- Add persistence beyond CSV (e.g., SQLite) so expenses survive accidental imports.
- Introduce budget goals and alerts when categories exceed thresholds.
- Build automated tests around the service and reporting layers.
