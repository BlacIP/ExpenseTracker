package com.expensetracker.service;
import com.expensetracker.model.Expense;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
public class ExpenseService {
    private static final DateTimeFormatter CSV_DATE_FORMAT = DateTimeFormatter.ISO_LOCAL_DATE;
    private final List<Expense> expenses = new ArrayList<>();
    private int nextId = 1;
    public Expense addExpense(double amount, String category, String note) {
        if (amount < 0) {
            throw new IllegalArgumentException("Amount must be >= 0");
        }
        if (category == null || category.trim().isEmpty()) {
            throw new IllegalArgumentException("Category must not be blank");
        }
        String safeCategory = category.trim();
        String safeNote = note == null ? "" : note.trim();
        Expense expense = new Expense(nextId++, amount, safeCategory, LocalDate.now(), safeNote);
        expenses.add(expense);
        return expense;
    }
    public List<Expense> getAllExpenses() { return new ArrayList<>(expenses); }
    public Map<String, List<Expense>> groupByCategory() {
        Map<String, List<Expense>> grouped = new HashMap<>();
        for (Expense expense : expenses) {
            grouped.computeIfAbsent(expense.getCategory(), key -> new ArrayList<>()).add(expense);
        }
        return grouped;
    }
    public Map<String, Double> totalsByCategory() {
        Map<String, Double> totals = new HashMap<>();
        for (Expense expense : expenses) {
            totals.merge(expense.getCategory(), expense.getAmount(), Double::sum);
        }
        return totals;
    }
    public Map<YearMonth, List<Expense>> groupByMonth() {
        Map<YearMonth, List<Expense>> grouped = new HashMap<>();
        for (Expense expense : expenses) {
            YearMonth key = YearMonth.from(expense.getDate());
            grouped.computeIfAbsent(key, ignored -> new ArrayList<>()).add(expense);
        }
        return grouped;
    }
    public Map<YearMonth, Double> totalsByMonth() {
        Map<YearMonth, Double> totals = new HashMap<>();
        for (Expense expense : expenses) {
            YearMonth key = YearMonth.from(expense.getDate());
            totals.merge(key, expense.getAmount(), Double::sum);
        }
        return totals;
    }
    public double totalAmount() {
        double total = 0;
        for (Expense expense : expenses) {
            total += expense.getAmount();
        }
        return total;
    }
    public void exportCsv(Path path) throws IOException {
        if (path == null) {
            throw new IllegalArgumentException("Path must not be null");
        }
        if (Files.exists(path) && Files.isDirectory(path)) {
            throw new IOException("Path points to a directory: " + path);
        }
        if (path.getParent() != null) {
            Files.createDirectories(path.getParent());
        }
        try (BufferedWriter writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING)) {
            writer.write("id,amount,category,date,note");
            writer.newLine();
            for (Expense expense : expenses) {
                writer.append(String.valueOf(expense.getId())).append(',')
                        .append(formatAmount(expense.getAmount())).append(',')
                        .append(escape(expense.getCategory())).append(',')
                        .append(expense.getDate().format(CSV_DATE_FORMAT)).append(',')
                        .append(escape(expense.getNote()));
                writer.newLine();
            }
        }
    }
    public int importCsv(Path path) throws IOException {
        if (path == null) {
            throw new IllegalArgumentException("Path must not be null");
        }
        if (!Files.exists(path)) {
            throw new IOException("File does not exist: " + path);
        }
        if (Files.isDirectory(path)) {
            throw new IOException("Path points to a directory: " + path);
        }
        int imported = 0;
        int maxId = nextId - 1;
        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String line;
            boolean isFirstLine = true;
            while ((line = reader.readLine()) != null) {
                if (isFirstLine) {
                    isFirstLine = false;
                    if (line.trim().startsWith("id,")) {
                        continue;
                    }
                }
                if (line.trim().isEmpty()) {
                    continue;
                }
                Expense expense = parseCsv(line);
                upsertExpense(expense);
                imported++;
                if (expense.getId() > maxId) {
                    maxId = expense.getId();
                }
            }
        }
        nextId = Math.max(nextId, maxId + 1);
        return imported;
    }
    private void upsertExpense(Expense candidate) {
        for (int i = 0; i < expenses.size(); i++) {
            if (expenses.get(i).getId() == candidate.getId()) {
                expenses.set(i, candidate);
                return;
            }
        }
        expenses.add(candidate);
        expenses.sort((a, b) -> Integer.compare(a.getId(), b.getId()));
    }
    private Expense parseCsv(String line) {
        List<String> columns = splitCsv(line);
        if (columns.size() < 5) {
            throw new IllegalArgumentException("Invalid CSV line: " + line);
        }
        int id = Integer.parseInt(columns.get(0).trim());
        double amount = Double.parseDouble(columns.get(1).trim());
        String category = columns.get(2).trim();
        LocalDate date = LocalDate.parse(columns.get(3).trim(), CSV_DATE_FORMAT);
        String note = columns.get(4);
        return new Expense(id, amount, category, date, note);
    }
    private List<String> splitCsv(String line) {
        List<String> columns = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;
        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);
            if (inQuotes) {
                if (ch == '"') {
                    if (i + 1 < line.length() && line.charAt(i + 1) == '"') {
                        current.append('"');
                        i++;
                    } else {
                        inQuotes = false;
                    }
                } else {
                    current.append(ch);
                }
            } else {
                if (ch == '"') {
                    inQuotes = true;
                } else if (ch == ',') {
                    columns.add(current.toString());
                    current.setLength(0);
                } else {
                    current.append(ch);
                }
            }
        }
        columns.add(current.toString());
        return columns;
    }
    private String formatAmount(double amount) {
        return String.format(Locale.US, "%.2f", amount);
    }
    private String escape(String text) {
        if (text == null) {
            return "";
        }
        boolean needsQuoting = text.contains(",") || text.contains("\"") || text.contains("\n");
        String escaped = text.replace("\"", "\"\"");
        if (needsQuoting) {
            return '\"' + escaped + '\"';
        }
        return escaped;
    }
}
