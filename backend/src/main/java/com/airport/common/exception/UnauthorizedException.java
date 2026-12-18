package com.airport.common.exception;

/**
 * Thrown when the user cannot be identified (wrong email or password,
 * disabled account). GlobalExceptionHandler turns it into HTTP 401.
 */
public class UnauthorizedException extends RuntimeException {

    public UnauthorizedException(String message) {
        super(message);
    }
}
