package com.uber.user.exception;

/**
 * Duplicate User Exception
 * Thrown when attempting to create or update a user with email/phone that already exists.
 *
 * @author Uber Platform Team
 * @version 1.0.0
 */
public class DuplicateUserException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public DuplicateUserException(String message) {
        super(message);
    }

    public DuplicateUserException(String field, String value) {
        super(String.format("User already exists with %s: %s", field, value));
    }
}
