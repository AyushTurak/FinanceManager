package com.example.finance.Manager.dto;

import java.math.BigDecimal;

public class TransactionResponse {
    private Long id;
    private String type;
    private BigDecimal amount;
    private String category;
    private String date;
    private String description;

    public TransactionResponse() {}

    public TransactionResponse(Long id, String type, BigDecimal amount, String category, String date, String description) {
        this.id = id;
        this.type = type;
        this.amount = amount;
        this.category = category;
        this.date = date;
        this.description = description;
    }

    // Getters / Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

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
