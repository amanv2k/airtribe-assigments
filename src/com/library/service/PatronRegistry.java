package com.library.service;

import com.library.model.Patron;

import java.util.List;

/**
 * Abstraction for patron management operations.
 * LendingService depends on this interface, not the concrete PatronService,
 * satisfying the Dependency Inversion Principle.
 */
public interface PatronRegistry {
    Patron addPatron(String name, String email);
    boolean removePatron(int id);
    Patron findById(int id);
    List<Patron> findByName(String name);
    List<Patron> getAllPatrons();
    void updatePatron(int id, String newName, String newEmail);
    boolean patronExists(int id);
}
