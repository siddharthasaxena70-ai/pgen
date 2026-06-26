package com.mgtech.check;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;

public class AsyncMessageSender {

    public static void sendMessageAsync(String message) {
        CompletableFuture<Void> sendFuture = CompletableFuture.runAsync(() -> {
            try {
                // Simulate message sending delay
                TimeUnit.SECONDS.sleep(2);
                boolean isSent = sendMessage(message);
                if(isSent) {
                    System.out.println("Message sent successfully!");
                } else {
                    System.out.println("Message sending failed!");
                }
            } catch (InterruptedException e) {
                e.printStackTrace();
                System.out.println("Message sending failed due to interruption!");
            }
        });

        // Handle exception if any occurs during sending
        sendFuture.exceptionally(throwable -> {
            System.out.println("Message sending failed due to: " + throwable.getMessage());
            return null;
        });
    }

    private static boolean sendMessage(String message) {
        // Simulate server availability check
        boolean isServerAvailable = Math.random() < 0.8; // 80% chance of server availability
        if (!isServerAvailable) {
            throw new RuntimeException("Server is not available!");
        }

        // Simulate message sending logic
        System.out.println("Sending message: " + message);
        return true;
    }

    public static void main(String[] args) {
        String message = "Hello, this is an asynchronous message!";
        sendMessageAsync(message);

        // Do other tasks here while message sending is in progress
        System.out.println("Doing other tasks...");
    }
} 