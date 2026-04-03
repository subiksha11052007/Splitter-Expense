package com.expensesplitter.dao;

import com.expensesplitter.model.Person;
import com.expensesplitter.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Person entity.
 */
public class PersonDAO {

    public void createTable() throws SQLException {
        String sql = "CREATE TABLE IF NOT EXISTS person (" +
                "id TEXT PRIMARY KEY," +
                "name TEXT NOT NULL," +
                "balance REAL DEFAULT 0.0" +
                ")";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        }
    }

    public void save(Person person) throws SQLException {
        String sql = "INSERT OR REPLACE INTO person (id, name, balance) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, person.getId());
            pstmt.setString(2, person.getName());
            pstmt.setDouble(3, person.getBalance());
            pstmt.executeUpdate();
        }
    }

    public Person findById(String id) throws SQLException {
        String sql = "SELECT * FROM person WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, id);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                Person person = new Person(rs.getString("id"), rs.getString("name"));
                person.setBalance(rs.getDouble("balance"));
                return person;
            }
        }
        return null;
    }

    public List<Person> findAll() throws SQLException {
        List<Person> persons = new ArrayList<>();
        String sql = "SELECT * FROM person";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Person person = new Person(rs.getString("id"), rs.getString("name"));
                person.setBalance(rs.getDouble("balance"));
                persons.add(person);
            }
        }
        return persons;
    }

    public void update(Person person) throws SQLException {
        save(person); // Since INSERT OR REPLACE
    }

    public void delete(String id) throws SQLException {
        String sql = "DELETE FROM person WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, id);
            pstmt.executeUpdate();
        }
    }
}