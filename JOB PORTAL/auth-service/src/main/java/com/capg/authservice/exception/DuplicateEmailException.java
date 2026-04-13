package com.capg.authservice.exception;

/**
 * Thrown when a user tries to register with an email that is already in the database.
 */
public class DuplicateEmailException extends RuntimeException {
    public DuplicateEmailException(String message) {
        super(message);
    }
}