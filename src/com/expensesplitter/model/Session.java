package com.expensesplitter.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a session where expenses are recorded.
 */
public class Session {
    private String id;
    private String name;
    private List<Person> participants;
    private List<Expense> expenses;
    private boolean isActive;

    public Session(String id, String name) {
        this.id = id;
        this.name = name;
        this.participants = new ArrayList<>();
        this.expenses = new ArrayList<>();
        this.isActive = false;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public List<Person> getParticipants() {
        return participants;
    }

    public List<Expense> getExpenses() {
        return expenses;
    }

    public boolean isActive() {
        return isActive;
    }

    public void startSession() {
        this.isActive = true;
    }

    public void endSession() {
        this.isActive = false;
    }

    public void addParticipant(Person person) {
        if (!participants.contains(person)) {
            participants.add(person);
        }
    }

    public void addExpense(Expense expense) {
        if (isActive) {
            expenses.add(expense);
        } else {
            throw new IllegalStateException("Session is not active. Cannot add expense.");
        }
    }

    public double getTotalExpenses() {
        return expenses.stream().mapToDouble(Expense::getAmount).sum();
    }

    @Override
    public String toString() {
        return "Session{id='" + id + "', name='" + name + "', active=" + isActive + ", participants=" + participants.size() + ", expenses=" + expenses.size() + "}";
    }
}