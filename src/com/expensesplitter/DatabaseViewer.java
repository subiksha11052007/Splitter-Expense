package com.expensesplitter;

import com.expensesplitter.util.DatabaseConnection;
import com.expensesplitter.dao.PersonDAO;
import com.expensesplitter.dao.SessionDAO;
import com.expensesplitter.dao.ExpenseDAO;
import com.expensesplitter.model.Person;
import com.expensesplitter.model.Session;
import com.expensesplitter.model.Expense;

import java.sql.*;
import java.util.List;

/**
 * Utility class to view database contents.
 */
public class DatabaseViewer {
    public static void main(String[] args) {
        try {
            System.out.println("=== DATABASE CONTENTS ===\n");

            // Show person table
            System.out.println("PERSONS:");
            try (Connection conn0 = DatabaseConnection.getConnection();
                 Statement stmt0 = conn0.createStatement();
                 ResultSet rs0 = stmt0.executeQuery("SELECT * FROM person")) {
                while (rs0.next()) {
                    System.out.println("  ID: " + rs0.getString("id") +
                                     ", Name: " + rs0.getString("name") +
                                     ", Balance: " + rs0.getDouble("balance"));
                }
            }
            System.out.println();

            // Raw SQL query to show all tables
            System.out.println("=== RAW DATABASE TABLES ===");

            // Show person table
            System.out.println("PERSON table:");
            try (Connection conn1 = DatabaseConnection.getConnection();
                 Statement stmt1 = conn1.createStatement();
                 ResultSet rs1 = stmt1.executeQuery("SELECT * FROM person")) {
                while (rs1.next()) {
                    System.out.println("  ID: " + rs1.getString("id") +
                                     ", Name: " + rs1.getString("name") +
                                     ", Balance: " + rs1.getDouble("balance"));
                }
            }

            System.out.println("\nSESSION table:");
            try (Connection conn2 = DatabaseConnection.getConnection();
                 Statement stmt2 = conn2.createStatement();
                 ResultSet rs2 = stmt2.executeQuery("SELECT * FROM session")) {
                while (rs2.next()) {
                    System.out.println("  ID: " + rs2.getString("id") +
                                     ", Name: " + rs2.getString("name") +
                                     ", Active: " + (rs2.getInt("is_active") == 1));
                }
            }

            System.out.println("\nEXPENSE table:");
            try (Connection conn3 = DatabaseConnection.getConnection();
                 Statement stmt3 = conn3.createStatement();
                 ResultSet rs3 = stmt3.executeQuery("SELECT * FROM expense")) {
                while (rs3.next()) {
                    System.out.println("  ID: " + rs3.getString("id") +
                                     ", Session: " + rs3.getString("session_id") +
                                     ", Payer: " + rs3.getString("payer_id") +
                                     ", Amount: " + rs3.getDouble("amount") +
                                     ", Description: " + rs3.getString("description") +
                                     ", Timestamp: " + rs3.getString("timestamp"));
                }
            }

            System.out.println("\nSESSION_PARTICIPANTS table:");
            try (Connection conn4 = DatabaseConnection.getConnection();
                 Statement stmt4 = conn4.createStatement();
                 ResultSet rs4 = stmt4.executeQuery("SELECT * FROM session_participants")) {
                while (rs4.next()) {
                    System.out.println("  Session: " + rs4.getString("session_id") +
                                     ", Person: " + rs4.getString("person_id"));
                }
            }

        } catch (Exception e) {
            System.err.println("Error viewing database: " + e.getMessage());
            e.printStackTrace();
        }
    }
}