package com.kamil.TaskManagement.exception;

// Thrown when a new entity would duplicate a value that must be unique, e.g. a username or email (returned as 409)
public class AlreadyExistsException extends RuntimeException {
    public AlreadyExistsException(String message) {
        super(message);
    }
}
