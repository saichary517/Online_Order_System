package com.orderpaymentsystem.userservice.exception;

/**
 * Thrown when attempting to register with an already existing email.
 */
public class DuplicateEmailException extends RuntimeException {

    public DuplicateEmailException(String email) {
        super("Email already registered: " + email);
    }
}
