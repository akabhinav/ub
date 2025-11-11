package com.uber.location.exception;

public class LocationNotFoundException extends RuntimeException {

    public LocationNotFoundException(String message) {
        super(message);
    }

    public LocationNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }

    public static LocationNotFoundException forUser(String userId) {
        return new LocationNotFoundException("Location not found for user: " + userId);
    }

    public static LocationNotFoundException forRide(String rideId) {
        return new LocationNotFoundException("Location not found for ride: " + rideId);
    }
}
