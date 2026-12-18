package com.airport.common.exception;

/**
 * Thrown when the logged-in user is not allowed to act on THIS record
 * (for example an ADMIN trying to delete another ADMIN).
 * GlobalExceptionHandler turns it into an HTTP 403 response with this message.
 */
public class ForbiddenException extends RuntimeException {

    public ForbiddenException(String message) {
        super(message);
    }
}
