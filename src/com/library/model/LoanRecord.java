package com.library.model;

import java.time.LocalDate;

/**
 * Tracks a single book checkout transaction.
 */
public class LoanRecord {

    private String isbn;
    private int patronId;
    private LocalDate checkoutDate;
    private LocalDate returnDate;
    private boolean returned;

    public LoanRecord(String isbn, int patronId) {
        this.isbn = isbn;
        this.patronId = patronId;
        this.checkoutDate = LocalDate.now();
        this.returned = false;
    }

    public String getIsbn() {
        return isbn;
    }

    public int getPatronId() {
        return patronId;
    }

    public LocalDate getCheckoutDate() {
        return checkoutDate;
    }

    public LocalDate getReturnDate() {
        return returnDate;
    }

    public boolean isReturned() {
        return returned;
    }

    public void markReturned() {
        this.returned = true;
        this.returnDate = LocalDate.now();
    }

    @Override
    public String toString() {
        return "LoanRecord{" +
                "isbn='" + isbn + '\'' +
                ", patronId=" + patronId +
                ", checkoutDate=" + checkoutDate +
                ", returnDate=" + (returnDate != null ? returnDate : "not returned") +
                '}';
    }
}
