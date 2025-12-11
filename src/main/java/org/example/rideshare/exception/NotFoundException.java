package org.example.rideshare.exception;

// Not found exception
public class NotFoundException extends RuntimeException {
    public NotFoundException(String message) {
        super(message);
    }
}

