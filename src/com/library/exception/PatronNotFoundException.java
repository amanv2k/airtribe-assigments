package com.library.exception;

public class PatronNotFoundException extends RuntimeException {
    public PatronNotFoundException(int id) {
        super("No patron found with ID: " + id);
    }
}
