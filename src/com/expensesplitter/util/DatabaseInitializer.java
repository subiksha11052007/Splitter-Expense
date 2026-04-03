package com.expensesplitter.util;

import com.expensesplitter.dao.PersonDAO;
import com.expensesplitter.dao.ExpenseDAO;
import com.expensesplitter.dao.SessionDAO;

import java.sql.SQLException;

/**
 * Initializes the database tables.
 */
public class DatabaseInitializer {

    public static void initialize() throws SQLException {
        PersonDAO personDAO = new PersonDAO();
        personDAO.createTable();

        SessionDAO sessionDAO = new SessionDAO();
        sessionDAO.createTable();

        ExpenseDAO expenseDAO = new ExpenseDAO();
        expenseDAO.createTable();
    }
}