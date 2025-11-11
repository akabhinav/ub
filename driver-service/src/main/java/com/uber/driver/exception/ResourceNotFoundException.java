package com.uber.driver.exception;

public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }

    public ResourceNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }

    public static ResourceNotFoundException driverNotFound(Long driverId) {
        return new ResourceNotFoundException("Driver not found with ID: " + driverId);
    }

    public static ResourceNotFoundException documentNotFound(Long documentId) {
        return new ResourceNotFoundException("Document not found with ID: " + documentId);
    }
}
