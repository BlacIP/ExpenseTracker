package com.expensetracker.console;
import com.expensetracker.model.Expense;
import com.expensetracker.service.ExpenseService;
import com.expensetracker.service.report.CategoryReport;
import com.expensetracker.service.report.MonthlyReport;
import com.expensetracker.service.report.Reportable;
import java.io.IOException;
import java.nio.file.Path;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;
public class ExpenseTracker {
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.US);
    private final ExpenseService service;
    private final Scanner scanner;
    private final Reportable categoryReport = new CategoryReport();
    private final Reportable monthlyReport = new MonthlyReport();
    public ExpenseTracker(ExpenseService service, Scanner scanner) {
        this.service = service;
        this.scanner = scanner;
    }
    public void run() {
        System.out.println("Welcome to ExpenseTracker!");
        boolean running = true;
        while (running) {
            printMenu();
            int choice = readInt("Choose option: ");
            switch (choice) {
                case 1:
                    handleAddExpense();
                    break;
                case 2:
                    handleListExpenses();
                    break;
                case 3:
                    handleCategoryReport();
                    break;
                case 4:
                    handleMonthlyReport();
                    break;
                case 5:
                    handleExport();
                    break;
                case 6:
                    handleImport();
                    break;
                case 7:
                    running = false;
                    break;
                default:
                    System.out.println("Invalid option!");
            }
        }
        System.out.println("Goodbye!");
    }
    private void printMenu() {
        System.out.println("\n1. Add Expense");
        System.out.println("2. View Expenses");
        System.out.println("3. Totals by Category");
        System.out.println("4. Monthly Summary");
        System.out.println("5. Export to CSV");
        System.out.println("6. Import from CSV");
        System.out.println("7. Exit");
    }
    private void handleAddExpense() {
        double amount = readDouble("Enter amount: ");
        String category = readRequired("Enter category: ");
        System.out.print("Enter note (optional): ");
        String note = scanner.nextLine();
        try {
            Expense expense = service.addExpense(amount, category, note);
            System.out.println("Added: " + expense);
        } catch (IllegalArgumentException ex) {
            System.out.println("Error: " + ex.getMessage());
        }
    }
    private void handleListExpenses() {
        List<Expense> expenses = service.getAllExpenses();
        if (expenses.isEmpty()) {
            System.out.println("No expenses recorded yet.");
            return;
        }
        System.out.println("All Expenses:");
        for (Expense expense : expenses) {
            System.out.printf(Locale.US, "#%d | %s | %.2f | %s | %s%n",
                    expense.getId(),
                    expense.getCategory(),
                    expense.getAmount(),
                    expense.getDate().format(DATE_FORMAT),
                    expense.getNote());
        }
        System.out.printf(Locale.US, "Total: %.2f%n", service.totalAmount());
    }
    private void handleCategoryReport() {
        System.out.println("Category Totals:");
        String report = categoryReport.buildReport(service.getAllExpenses());
        System.out.print(report);
    }
    private void handleMonthlyReport() {
        System.out.println("Monthly Summary:");
        String report = monthlyReport.buildReport(service.getAllExpenses());
        System.out.print(report);
    }
    private void handleExport() {
        String pathInput = readRequired("Enter file path to export CSV: ");
        try {
            Path target = Path.of(pathInput);
            service.exportCsv(target);
            System.out.println("Export complete: " + target.toAbsolutePath());
        } catch (IOException | IllegalArgumentException ex) {
            System.out.println("Export failed: " + ex.getMessage());
        }
    }
    private void handleImport() {
        String pathInput = readRequired("Enter file path to import CSV: ");
        try {
            Path source = Path.of(pathInput);
            int imported = service.importCsv(source);
            System.out.println("Imported records: " + imported + " from " + source.toAbsolutePath());
        } catch (IOException | IllegalArgumentException ex) {
            System.out.println("Import failed: " + ex.getMessage());
        }
    }
    private int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            if (scanner.hasNextInt()) {
                int value = scanner.nextInt();
                scanner.nextLine();
                return value;
            }
            System.out.println("Please enter a whole number.");
            scanner.nextLine();
        }
    }
    private double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            if (scanner.hasNextDouble()) {
                double value = scanner.nextDouble();
                scanner.nextLine();
                return value;
            }
            System.out.println("Please enter a valid amount.");
            scanner.nextLine();
        }
    }
    private String readRequired(String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = scanner.nextLine().trim();
            if (!value.isEmpty()) {
                return value;
            }
            System.out.println("Value cannot be blank.");
        }
    }
}
