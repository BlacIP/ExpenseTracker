package com.expensetracker.console;
import com.expensetracker.service.ExpenseService;
import java.util.Scanner;
public class ConsoleApp {
    public static void main(String[] args) {
        ExpenseService service = new ExpenseService();
        try (Scanner scanner = new Scanner(System.in)) {
            ExpenseTracker tracker = new ExpenseTracker(service, scanner);
            tracker.run();
        }
    }
}
