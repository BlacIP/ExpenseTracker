package com.expensetracker.model;
import java.time.LocalDate;
public class Expense {
    private int id;
    private double amount;
    private String category;
    private LocalDate date;
    private String note;
    public Expense(int id, double amount, String category, LocalDate date, String note) {
        this.id = id; this.amount = amount; this.category = category; this.date = date; this.note = note;
    }
    public int getId() { return id; }
    public double getAmount() { return amount; }
    public String getCategory() { return category; }
    public LocalDate getDate() { return date; }
    public String getNote() { return note; }
    @Override public String toString() { return id + " | " + category + " | " + amount + " | " + date + " | " + note; }
}
