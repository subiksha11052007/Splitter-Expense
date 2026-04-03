package com.expensesplitter.model;

import java.time.LocalDateTime;

/**
 * Represents an expense paid by a person.
 */
public class Expense {
    private String id;
    private Person payer;
    private double amount;
    private String description;
    private LocalDateTime timestamp;

    public Expense(String id, Person payer, double amount, String description) {
        this.id = id;
        this.payer = payer;
        this.amount = amount;
        this.description = description;
        this.timestamp = LocalDateTime.now();
    }

    public String getId() {
        return id;
    }

    public Person getPayer() {
        return payer;
    }

    public double getAmount() {
        return amount;
    }

    public String getDescription() {
        return description;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    @Override
    public String toString() {
        return "Expense{id='" + id + "', payer=" + payer.getName() + ", amount=" + amount + ", description='" + description + "', timestamp=" + timestamp + "}";
    }
}