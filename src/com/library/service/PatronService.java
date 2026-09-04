package com.library.service;

import com.library.exception.PatronNotFoundException;
import com.library.model.Patron;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

public class PatronService implements PatronRegistry {

    private static final Logger logger = Logger.getLogger(PatronService.class.getName());

    private Map<Integer, Patron> patrons;
    private int nextId;

    public PatronService() {
        this.patrons = new HashMap<>();
        this.nextId = 1;
    }

    @Override
    public Patron addPatron(String name, String email) {
        Patron patron = new Patron(nextId, name, email);
        patrons.put(nextId, patron);
        nextId++;
        logger.info("Patron added: " + name + " (ID: " + patron.getId() + ")");
        return patron;
    }

    @Override
    public boolean removePatron(int id) {
        Patron removed = patrons.remove(id);
        if (removed == null) {
            throw new PatronNotFoundException(id);
        }
        logger.info("Patron removed: " + removed.getName());
        return true;
    }

    @Override
    public Patron findById(int id) {
        Patron patron = patrons.get(id);
        if (patron == null) {
            throw new PatronNotFoundException(id);
        }
        return patron;
    }

    @Override
    public List<Patron> findByName(String name) {
        List<Patron> result = new ArrayList<>();
        for (Patron patron : patrons.values()) {
            if (patron.getName().toLowerCase().contains(name.toLowerCase())) {
                result.add(patron);
            }
        }
        return result;
    }

    @Override
    public List<Patron> getAllPatrons() {
        return new ArrayList<>(patrons.values());
    }

    @Override
    public void updatePatron(int id, String newName, String newEmail) {
        Patron patron = findById(id);
        patron.setName(newName);
        patron.setEmail(newEmail);
        logger.info("Patron updated: " + id);
    }

    @Override
    public boolean patronExists(int id) {
        return patrons.containsKey(id);
    }
}
