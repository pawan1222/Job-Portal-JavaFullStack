package com.capg.authservice.exception;

/**
 * Thrown when a login attempt fails due to an incorrect password or unauthorized access.
 */
public class InvalidCredentialsException extends RuntimeException {
    public InvalidCredentialsException(String message) {
        super(message);
    }
}