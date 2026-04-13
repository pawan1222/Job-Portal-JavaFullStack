package com.capg.authservice.exception;

/**
 * Thrown when the system cannot find a user based on their ID or email.
 */
public class UserNotFoundException extends RuntimeException {
    public UserNotFoundException(String message) {
        super(message);
    }
}