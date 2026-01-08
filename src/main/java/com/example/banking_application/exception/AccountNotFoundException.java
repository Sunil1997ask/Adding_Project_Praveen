package com.example.banking_application.exception;

public class AccountNotFoundException extends RuntimeException {

    // Constructor with a message
    public AccountNotFoundException(String message) {
        super(message);
    }

    // Constructor with a message and cause
    public AccountNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
