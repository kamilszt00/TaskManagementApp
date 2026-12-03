package com.kamil.TaskManagement.exception;

// Thrown when something cannot be deleted because other data still depends on it (returned as 409)
public class EntityInUseException extends RuntimeException {
    public EntityInUseException(String message) {
        super(message);
    }
}
