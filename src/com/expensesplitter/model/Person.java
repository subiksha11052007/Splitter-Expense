package com.expensesplitter.model;

/**
 * Represents a person participating in expense splitting.
 * Extends Entity to demonstrate inheritance.
 */
public class Person extends Entity {
    private double balance;

    public Person(String id, String name) {
        super(id, name);
        this.balance = 0.0;
    }

    public double getBalance() {
        return balance;
    }

    public void setBalance(double balance) {
        this.balance = balance;
    }

    public void addToBalance(double amount) {
        this.balance += amount;
    }

    @Override
    public String toString() {
        return "Person{id='" + id + "', name='" + name + "', balance=" + balance + "}";
    }
}