package com.expensesplitter.exception;

/**
 * Custom exception for expense splitter operations.
 * Demonstrates exception handling.
 */
public class ExpenseSplitterException extends Exception {
    public ExpenseSplitterException(String message) {
        super(message);
    }

    public ExpenseSplitterException(String message, Throwable cause) {
        super(message, cause);
    }
}