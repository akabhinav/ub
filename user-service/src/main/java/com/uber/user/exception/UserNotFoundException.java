package com.uber.user.exception;

/**
 * User Not Found Exception
 * Thrown when a requested user cannot be found in the system.
 *
 * @author Uber Platform Team
 * @version 1.0.0
 */
public class UserNotFoundException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public UserNotFoundException(String message) {
        super(message);
    }

    public UserNotFoundException(Long userId) {
        super("User not found with id: " + userId);
    }

    public UserNotFoundException(String field, String value) {
        super(String.format("User not found with %s: %s", field, value));
    }
}
