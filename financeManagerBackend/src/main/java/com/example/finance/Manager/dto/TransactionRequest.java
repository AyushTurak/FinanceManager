package com.example.finance.Manager.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public class TransactionRequest {

    @NotNull
    private String type; // "INCOME" or "EXPENSE"

    @NotNull @DecimalMin(value = "0.01")
    private BigDecimal amount;

    @NotBlank
    private String category;

    @NotBlank
    private String date; // ISO yyyy-MM-dd

    private String description;

    public TransactionRequest() {}

    // Getters / Setters
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
