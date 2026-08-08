package com.airtribe.learntrack.exception;

/**
 * Thrown when user input fails validation (empty fields, bad format, etc.).
 */
public class InvalidInputException extends Exception {
    public InvalidInputException(String message) {
        super(message);
    }
}
