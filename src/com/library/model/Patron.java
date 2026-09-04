package com.library.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a library patron (member).
 */
public class Patron {

    private int id;
    private String name;
    private String email;
    // keeps track of all books this patron has borrowed (by ISBN)
    private List<String> borrowingHistory;

    public Patron(int id, String name, String email) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.borrowingHistory = new ArrayList<>();
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public List<String> getBorrowingHistory() {
        return new ArrayList<>(borrowingHistory);
    }

    public void addToBorrowingHistory(String isbn) {
        borrowingHistory.add(isbn);
    }

    @Override
    public String toString() {
        return "Patron{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", email='" + email + '\'' +
                ", totalBorrows=" + borrowingHistory.size() +
                '}';
    }
}
