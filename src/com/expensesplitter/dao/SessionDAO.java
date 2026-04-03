package com.expensesplitter.dao;

import com.expensesplitter.model.Session;
import com.expensesplitter.model.Person;
import com.expensesplitter.model.Expense;
import com.expensesplitter.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Session entity.
 */
public class SessionDAO {

    public void createTable() throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "CREATE TABLE IF NOT EXISTS session (" +
                    "id TEXT PRIMARY KEY," +
                    "name TEXT NOT NULL," +
                    "is_active INTEGER DEFAULT 0" +
                    ")";
            try (Statement stmt = conn.createStatement()) {
                stmt.execute(sql);
            }

            // Create session_participants table
            String sql2 = "CREATE TABLE IF NOT EXISTS session_participants (" +
                    "session_id TEXT," +
                    "person_id TEXT," +
                    "PRIMARY KEY (session_id, person_id)," +
                    "FOREIGN KEY (session_id) REFERENCES session(id)," +
                    "FOREIGN KEY (person_id) REFERENCES person(id)" +
                    ")";
            try (Statement stmt2 = conn.createStatement()) {
                stmt2.execute(sql2);
            }
        }
    }

    public void save(Session session) throws SQLException {
        String sql = "INSERT OR REPLACE INTO session (id, name, is_active) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, session.getId());
            pstmt.setString(2, session.getName());
            pstmt.setInt(3, session.isActive() ? 1 : 0);
            pstmt.executeUpdate();
        }

        // Save participants
        saveParticipants(session);
    }

    private void saveParticipants(Session session) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection()) {
            // First delete existing
            String deleteSql = "DELETE FROM session_participants WHERE session_id = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(deleteSql)) {
                pstmt.setString(1, session.getId());
                pstmt.executeUpdate();
            }

            // Insert new
            String insertSql = "INSERT INTO session_participants (session_id, person_id) VALUES (?, ?)";
            try (PreparedStatement pstmt = conn.prepareStatement(insertSql)) {
                for (Person person : session.getParticipants()) {
                    pstmt.setString(1, session.getId());
                    pstmt.setString(2, person.getId());
                    pstmt.executeUpdate();
                }
            }
        }
    }

    public Session findById(String id) throws SQLException {
        String sql = "SELECT * FROM session WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, id);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                Session session = new Session(rs.getString("id"), rs.getString("name"));
                if (rs.getInt("is_active") == 1) {
                    session.startSession();
                }

                // Load participants
                loadParticipants(session);
                // Load expenses
                loadExpenses(session);

                return session;
            }
        }
        return null;
    }

    private void loadParticipants(Session session) throws SQLException {
        String sql = "SELECT person_id FROM session_participants WHERE session_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, session.getId());
            ResultSet rs = pstmt.executeQuery();
            PersonDAO personDAO = new PersonDAO();
            while (rs.next()) {
                Person person = personDAO.findById(rs.getString("person_id"));
                if (person != null) {
                    session.addParticipant(person);
                }
            }
        }
    }

    private void loadExpenses(Session session) throws SQLException {
        ExpenseDAO expenseDAO = new ExpenseDAO();
        List<Expense> allExpenses = expenseDAO.findAll();
        for (Expense expense : allExpenses) {
            if (session.getId().equals(expense.getSessionId())) {
                session.addExpense(expense);
            }
        }
    }

    public List<Session> findAll() throws SQLException {
        List<Session> sessions = new ArrayList<>();
        String sql = "SELECT * FROM session";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Session session = new Session(rs.getString("id"), rs.getString("name"));
                if (rs.getInt("is_active") == 1) {
                    session.startSession();
                }
                loadParticipants(session);
                loadExpenses(session);
                sessions.add(session);
            }
        }
        return sessions;
    }

    public void update(Session session) throws SQLException {
        save(session);
    }

    public void delete(String id) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection()) {
            // Delete expenses first
            ExpenseDAO expenseDAO = new ExpenseDAO();
            List<Expense> expenses = expenseDAO.findAll();
            for (Expense expense : expenses) {
                if (id.equals(expense.getSessionId())) {
                    expenseDAO.delete(expense.getId());
                }
            }

            // Delete participants
            String deleteParticipantsSql = "DELETE FROM session_participants WHERE session_id = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(deleteParticipantsSql)) {
                pstmt.setString(1, id);
                pstmt.executeUpdate();
            }

            // Delete session
            String deleteSessionSql = "DELETE FROM session WHERE id = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(deleteSessionSql)) {
                pstmt.setString(1, id);
                pstmt.executeUpdate();
            }
        }
    }
}