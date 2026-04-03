package com.expensesplitter.service;

import com.expensesplitter.model.Person;
import com.expensesplitter.model.Session;
import com.expensesplitter.model.Expense;
import com.expensesplitter.exception.ExpenseSplitterException;

import java.util.*;

/**
 * Service for calculating settlements.
 */
public class SettlementService {

    /**
     * Calculates settlements for a session.
     * @param session The session to settle.
     * @return List of settlement instructions.
     * @throws ExpenseSplitterException if calculation fails.
     */
    public List<String> calculateSettlements(Session session) throws ExpenseSplitterException {
        try {
            List<Person> participants = session.getParticipants();
            if (participants.isEmpty()) {
                throw new ExpenseSplitterException("No participants in the session.");
            }

            double totalExpenses = session.getTotalExpenses();
            double sharePerPerson = totalExpenses / participants.size();

            // Calculate balances
            Map<Person, Double> balances = new HashMap<>();
            for (Person person : participants) {
                double paid = session.getExpenses().stream()
                        .filter(e -> e.getPayer().equals(person))
                        .mapToDouble(Expense::getAmount)
                        .sum();
                double balance = paid - sharePerPerson;
                balances.put(person, balance);
            }

            // Find who owes and who is owed
            List<Person> debtors = new ArrayList<>();
            List<Person> creditors = new ArrayList<>();

            for (Map.Entry<Person, Double> entry : balances.entrySet()) {
                if (entry.getValue() < 0) {
                    debtors.add(entry.getKey());
                } else if (entry.getValue() > 0) {
                    creditors.add(entry.getKey());
                }
            }

            // Simple settlement: debtors pay to the main creditor
            List<String> settlements = new ArrayList<>();
            if (!creditors.isEmpty()) {
                Person mainCreditor = creditors.get(0); // Assuming one main creditor for simplicity
                for (Person debtor : debtors) {
                    double amount = -balances.get(debtor);
                    settlements.add(debtor.getName() + " pays ₹" + String.format("%.2f", amount) + " to " + mainCreditor.getName());
                }
                settlements.add(mainCreditor.getName() + " receives ₹" + String.format("%.2f", balances.get(mainCreditor)));
            }

            return settlements;
        } catch (Exception e) {
            throw new ExpenseSplitterException("Error calculating settlements: " + e.getMessage(), e);
        }
    }
}