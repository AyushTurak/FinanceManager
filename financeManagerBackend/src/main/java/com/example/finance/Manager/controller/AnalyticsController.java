package com.example.finance.Manager.controller;

import com.example.finance.Manager.dto.TransactionResponse;
import com.example.finance.Manager.model.User;
import com.example.finance.Manager.service.TransactionService;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Month;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/analytics")
public class AnalyticsController {

    private final TransactionService transactionService;

    public AnalyticsController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    // Helper: check login
    private User requireUser(HttpSession session) {
        User u = (User) session.getAttribute("user");
        if (u == null) throw new RuntimeException("Unauthorized");
        return u;
    }

    // 1. Category-wise breakdown
    @GetMapping("/category")
    public Map<String, BigDecimal> getCategoryWiseAnalytics(HttpSession session) {
        User user = requireUser(session);
        List<TransactionResponse> transactions = transactionService.listAll(user);

        return transactions.stream()
                .collect(Collectors.groupingBy(
                        TransactionResponse::getCategory,
                        Collectors.reducing(BigDecimal.ZERO, TransactionResponse::getAmount, BigDecimal::add)
                ));
    }

    // 2. Monthly summary
    @GetMapping("/monthly")
    public Map<String, BigDecimal> getMonthlySummary(HttpSession session) {
        User user = requireUser(session);
        List<TransactionResponse> transactions = transactionService.listAll(user);

        Map<String, BigDecimal> monthlySummary = new HashMap<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd"); // adjust to your date format

        transactions.forEach(t -> {
            LocalDate date = LocalDate.parse(t.getDate(), formatter);
            Month month = date.getMonth();
            String monthName = month.getDisplayName(TextStyle.SHORT, Locale.ENGLISH);

            monthlySummary.put(
                    monthName,
                    monthlySummary.getOrDefault(monthName, BigDecimal.ZERO).add(t.getAmount())
            );
        });

        return monthlySummary;
    }

    // 3. Income vs Expense
    @GetMapping("/summary")
    public Map<String, BigDecimal> getIncomeVsExpense(HttpSession session) {
        User user = requireUser(session);
        List<TransactionResponse> transactions = transactionService.listAll(user);

        BigDecimal income = transactions.stream()
                .filter(t -> "INCOME".equalsIgnoreCase(t.getType()))
                .map(TransactionResponse::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal expense = transactions.stream()
                .filter(t -> "EXPENSE".equalsIgnoreCase(t.getType()))
                .map(TransactionResponse::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Map<String, BigDecimal> summary = new HashMap<>();
        summary.put("income", income);
        summary.put("expense", expense);
        summary.put("net", income.subtract(expense));

        return summary;
    }
}
