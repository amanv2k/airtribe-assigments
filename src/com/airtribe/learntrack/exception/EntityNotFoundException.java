package com.airtribe.learntrack.exception;

/**
 * Thrown when a requested student, course, or enrollment cannot be found.
 */
public class EntityNotFoundException extends Exception {
    public EntityNotFoundException(String message) {
        super(message);
    }
}
