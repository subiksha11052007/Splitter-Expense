package com.expensesplitter;

import com.expensesplitter.model.*;
import com.expensesplitter.service.SettlementService;
import com.expensesplitter.service.NotificationService;
import com.expensesplitter.exception.ExpenseSplitterException;
import com.expensesplitter.util.DatabaseInitializer;
import com.expensesplitter.dao.PersonDAO;
import com.expensesplitter.dao.SessionDAO;
import com.expensesplitter.dao.ExpenseDAO;

import java.util.List;
import java.util.ArrayList;
import java.util.Scanner;
import java.sql.SQLException;

/**
 * Main class to demonstrate the expense splitter system.
 */
public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        try {
            // Initialize database
            DatabaseInitializer.initialize();

            System.out.print("Enter session name: ");
            String sessionName = scanner.nextLine();

            // Create session
            Session session = new Session("session1", sessionName);
            SessionDAO sessionDAO = new SessionDAO();
            sessionDAO.save(session);

            System.out.print("Enter number of participants: ");
            int numParticipants = scanner.nextInt();
            scanner.nextLine(); // consume newline

            List<Person> participants = new ArrayList<>();
            PersonDAO personDAO = new PersonDAO();
            for (int i = 1; i <= numParticipants; i++) {
                System.out.print("Enter name for participant " + i + ": ");
                String name = scanner.nextLine();
                Person person = new Person(String.valueOf(i), name);
                participants.add(person);
                session.addParticipant(person);
                personDAO.save(person);
            }

            // Start session
            session.startSession();
            System.out.println("Session started: " + session.getName());

            // Add expenses interactively
            int expenseId = 1;
            while (true) {
                System.out.print("Enter payer name (or 'done' to finish): ");
                String payerName = scanner.nextLine();
                if (payerName.equalsIgnoreCase("done")) {
                    break;
                }

                Person payer = findPersonByName(participants, payerName);
                if (payer == null) {
                    System.out.println("Person not found. Try again.");
                    continue;
                }

                System.out.print("Enter amount: ₹");
                double amount = scanner.nextDouble();
                scanner.nextLine(); // consume newline

                System.out.print("Enter description: ");
                String description = scanner.nextLine();

                Expense expense = new Expense("exp" + expenseId++, session.getId(), payer, amount, description);
                session.addExpense(expense);
                ExpenseDAO expenseDAO = new ExpenseDAO();
                expenseDAO.save(expense);
                System.out.println("Expense added.");
            }

            System.out.println("Expenses added. Total: ₹" + session.getTotalExpenses());

            // End session
            session.endSession();
            sessionDAO.update(session);
            System.out.println("Session ended.");

            // Calculate settlements
            SettlementService settlementService = new SettlementService();
            List<String> settlements = settlementService.calculateSettlements(session);

            // Send notifications
            NotificationService notificationService = new NotificationService();
            notificationService.sendNotifications(settlements);

            // Wait for notifications to finish
            Thread.sleep(4000);

            System.out.println("All settled!");

        } catch (ExpenseSplitterException | InterruptedException | SQLException e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        } finally {
            scanner.close();
        }
    }

    private static Person findPersonByName(List<Person> participants, String name) {
        for (Person person : participants) {
            if (person.getName().equalsIgnoreCase(name)) {
                return person;
            }
        }
        return null;
    }
}