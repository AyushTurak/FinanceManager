package com.example.finance.Manager.controller;

import com.example.finance.Manager.dto.MonthlySummaryResponse;
import com.example.finance.Manager.dto.TransactionRequest;
import com.example.finance.Manager.dto.TransactionResponse;
import com.example.finance.Manager.model.User;
import com.example.finance.Manager.service.TransactionService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "http://localhost:3000")
@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final TransactionService service;

    public TransactionController(TransactionService service) {
        this.service = service;
    }

    // Helper: Ensure user is logged in
    private User requireUser(HttpSession session) {
        User u = (User) session.getAttribute("user");
        if (u == null) throw new RuntimeException("Unauthorized");
        return u;
    }

    // Create transaction
    @PostMapping
    public ResponseEntity<TransactionResponse> create(
            @Valid @RequestBody TransactionRequest req,
            HttpSession session) {

        User user = requireUser(session);
        return ResponseEntity.ok(service.create(user, req));
    }

    // List all or filter by year & month
    @GetMapping
    public ResponseEntity<List<TransactionResponse>> listAll(
            @RequestParam(value = "year", required = false) Integer year,
            @RequestParam(value = "month", required = false) Integer month,
            HttpSession session) {

        User user = requireUser(session);

        if (year != null && month != null) {
            return ResponseEntity.ok(service.listByMonth(user, year, month));
        }
        return ResponseEntity.ok(service.listAll(user));
    }

    // Update transaction
    @PutMapping("/{id}")
    public ResponseEntity<TransactionResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody TransactionRequest req,
            HttpSession session) {

        User user = requireUser(session);
        return ResponseEntity.ok(service.update(user, id, req));
    }

    // Delete transaction
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable Long id,
            HttpSession session) {

        User user = requireUser(session);
        service.delete(user, id);
        return ResponseEntity.noContent().build();
    }

    // Get monthly summary
    @GetMapping("/summary")
    public ResponseEntity<MonthlySummaryResponse> summary(
            @RequestParam int year,
            @RequestParam int month,
            HttpSession session) {

        User user = requireUser(session);
        return ResponseEntity.ok(service.monthlySummary(user, year, month));
    }

    // Global error handler
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<String> handle(RuntimeException ex) {
        String msg = ex.getMessage() == null ? "Error" : ex.getMessage();
        if ("Unauthorized".equalsIgnoreCase(msg)) return ResponseEntity.status(401).body(msg);
        if (msg.startsWith("Forbidden")) return ResponseEntity.status(403).body(msg);
        if (msg.toLowerCase().contains("not found")) return ResponseEntity.status(404).body(msg);
        return ResponseEntity.badRequest().body(msg);
    }
}
