package com.expensesplitter.dao;

import com.expensesplitter.model.Expense;
import com.expensesplitter.model.Person;
import com.expensesplitter.util.DatabaseConnection;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Expense entity.
 */
public class ExpenseDAO {

    public void createTable() throws SQLException {
        String sql = "CREATE TABLE IF NOT EXISTS expense (" +
                "id TEXT PRIMARY KEY," +
                "session_id TEXT NOT NULL," +
                "payer_id TEXT NOT NULL," +
                "amount REAL NOT NULL," +
                "description TEXT," +
                "timestamp TEXT NOT NULL," +
                "FOREIGN KEY (payer_id) REFERENCES person(id)" +
                ")";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        }
    }

    public void save(Expense expense) throws SQLException {
        String sql = "INSERT OR REPLACE INTO expense (id, session_id, payer_id, amount, description, timestamp) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, expense.getId());
            pstmt.setString(2, expense.getSessionId());
            pstmt.setString(3, expense.getPayer().getId());
            pstmt.setDouble(4, expense.getAmount());
            pstmt.setString(5, expense.getDescription());
            pstmt.setString(6, expense.getTimestamp().toString());
            pstmt.executeUpdate();
        }
    }

    public Expense findById(String id) throws SQLException {
        String sql = "SELECT * FROM expense WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, id);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                PersonDAO personDAO = new PersonDAO();
                Person payer = personDAO.findById(rs.getString("payer_id"));
                return new Expense(rs.getString("id"), rs.getString("session_id"), payer, rs.getDouble("amount"), rs.getString("description"));
            }
        }
        return null;
    }

    public List<Expense> findAll() throws SQLException {
        List<Expense> expenses = new ArrayList<>();
        String sql = "SELECT * FROM expense";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            PersonDAO personDAO = new PersonDAO();
            while (rs.next()) {
                Person payer = personDAO.findById(rs.getString("payer_id"));
                Expense expense = new Expense(rs.getString("id"), rs.getString("session_id"), payer, rs.getDouble("amount"), rs.getString("description"));
                expenses.add(expense);
            }
        }
        return expenses;
    }

    public void update(Expense expense) throws SQLException {
        save(expense);
    }

    public void delete(String id) throws SQLException {
        String sql = "DELETE FROM expense WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, id);
            pstmt.executeUpdate();
        }
    }
}