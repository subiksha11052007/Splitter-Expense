package com.expensesplitter.service;

import com.expensesplitter.exception.ExpenseSplitterException;

import java.util.List;

/**
 * Service for handling notifications.
 * Uses threads for asynchronous notifications.
 */
public class NotificationService {

    /**
     * Sends notifications asynchronously.
     * @param messages List of messages to send.
     */
    public void sendNotifications(List<String> messages) {
        Thread notificationThread = new Thread(() -> {
            try {
                for (String message : messages) {
                    System.out.println("Notification: " + message);
                    Thread.sleep(1000); // Simulate delay
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.err.println("Notification thread interrupted: " + e.getMessage());
            }
        });
        notificationThread.start();
    }

    /**
     * Sends a single notification.
     * @param message The message to send.
     * @throws ExpenseSplitterException if sending fails.
     */
    public void sendNotification(String message) throws ExpenseSplitterException {
        try {
            System.out.println("Live Notification: " + message);
        } catch (Exception e) {
            throw new ExpenseSplitterException("Failed to send notification: " + e.getMessage(), e);
        }
    }
}