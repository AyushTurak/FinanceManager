package com.example.finance.Manager.controller;

import com.example.finance.Manager.dto.TransactionResponse;
import com.example.finance.Manager.model.User;
import com.example.finance.Manager.service.TransactionService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.*;

import java.io.PrintWriter;
import java.util.List;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final TransactionService transactionService;

    public ReportController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    // Helper: check login
    private User requireUser(HttpSession session) {
        User u = (User) session.getAttribute("user");
        if (u == null) throw new RuntimeException("Unauthorized");
        return u;
    }

    // Export to CSV
    @GetMapping("/csv")
    public void exportToCSV(HttpServletResponse response, HttpSession session) throws Exception {
        User user = requireUser(session);
        List<TransactionResponse> transactions = transactionService.listAll(user);

        response.setContentType("text/csv");
        response.setHeader("Content-Disposition", "attachment; filename=transactions.csv");

        PrintWriter writer = response.getWriter();
        writer.println("ID,Amount,Category,Date,Description,Type");

        for (TransactionResponse t : transactions) {
            writer.printf("%d,%.2f,%s,%s,%s,%s%n",
                    t.getId(), t.getAmount(), t.getCategory(), t.getDate(),
                    t.getDescription(), t.getType());
        }

        writer.flush();
    }

    // Export to PDF
    @GetMapping("/pdf")
    public void exportToPDF(HttpServletResponse response, HttpSession session) throws Exception {
        User user = requireUser(session);
        List<TransactionResponse> transactions = transactionService.listAll(user);

        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition", "attachment; filename=transactions.pdf");

        com.itextpdf.text.Document document = new com.itextpdf.text.Document();
        com.itextpdf.text.pdf.PdfWriter.getInstance(document, response.getOutputStream());

        document.open();
        document.add(new com.itextpdf.text.Paragraph("Transaction Report"));
        document.add(new com.itextpdf.text.Paragraph("User: " + user.getEmail()));
        document.add(new com.itextpdf.text.Paragraph(" "));

        for (TransactionResponse t : transactions) {
            document.add(new com.itextpdf.text.Paragraph(
                    String.format("ID: %d | Amount: %.2f | Category: %s | Date: %s | Type: %s | Desc: %s",
                            t.getId(), t.getAmount(), t.getCategory(), t.getDate(),
                            t.getType(), t.getDescription())
            ));
        }

        document.close();
    }
}
