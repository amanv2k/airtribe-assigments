package com.library.service;

import com.library.exception.BookNotAvailableException;
import com.library.model.Book;
import com.library.model.LoanRecord;
import com.library.model.Patron;
import com.library.observer.LibraryObserver;
import com.library.observer.LibrarySubject;
import com.library.observer.PatronNotificationObserver;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

/**
 * Handles checkout, return, and reservation.
 *
 * Implements LibrarySubject for the Observer pattern: patrons register as observers
 * when they reserve a checked-out book, and are notified (one at a time, FIFO) when it
 * becomes available.
 *
 * Depends on BookCatalog and PatronRegistry interfaces, not the concrete service classes,
 * satisfying the Dependency Inversion Principle.
 */
public class LendingService implements LibrarySubject {

    private static final Logger logger = Logger.getLogger(LendingService.class.getName());

    private final BookCatalog bookCatalog;
    private final PatronRegistry patronRegistry;
    private final List<LoanRecord> allLoanRecords;

    // isbn -> insertion-ordered map of (patronId -> observer).
    // LinkedHashMap gives FIFO order: the first entry is always the next patron to notify.
    // A single structure replaces the old two-structure approach (Queue + List) that could drift out of sync.
    private final Map<String, LinkedHashMap<Integer, LibraryObserver>> reservations;

    public LendingService(BookCatalog bookCatalog, PatronRegistry patronRegistry) {
        this.bookCatalog = bookCatalog;
        this.patronRegistry = patronRegistry;
        this.allLoanRecords = new ArrayList<>();
        this.reservations = new HashMap<>();
    }

    // ---- Core lending operations ----

    public void checkoutBook(String isbn, int patronId) {
        Book book = bookCatalog.findByIsbn(isbn);
        Patron patron = patronRegistry.findById(patronId);

        if (!book.isAvailable()) {
            throw new BookNotAvailableException(isbn);
        }

        book.setAvailable(false);
        patron.addToBorrowingHistory(isbn);
        allLoanRecords.add(new LoanRecord(isbn, patronId));

        logger.info("Checkout: " + patron.getName() + " borrowed '" + book.getTitle() + "'");
        System.out.println("Checked out '" + book.getTitle() + "' to " + patron.getName());
    }

    public void returnBook(String isbn, int patronId) {
        Book book = bookCatalog.findByIsbn(isbn);
        patronRegistry.findById(patronId); // validate patron exists

        LoanRecord activeRecord = findActiveRecord(isbn, patronId);
        if (activeRecord == null) {
            System.out.println("No active loan found for this patron and book.");
            return;
        }

        activeRecord.markReturned();
        book.setAvailable(true);
        logger.info("Return: '" + book.getTitle() + "' returned by patron " + patronId);
        System.out.println("'" + book.getTitle() + "' returned successfully.");

        // Notify exactly the next patron in the waitlist (FIFO), then dequeue them.
        notifyNextObserver(isbn, "The book '" + book.getTitle() + "' is now available! Come pick it up.");
    }

    public void reserveBook(String isbn, int patronId) {
        Book book = bookCatalog.findByIsbn(isbn);
        Patron patron = patronRegistry.findById(patronId);

        if (book.isAvailable()) {
            System.out.println("This book is already available — you can check it out directly.");
            return;
        }

        LinkedHashMap<Integer, LibraryObserver> waitList = reservations.get(isbn);
        if (waitList != null && waitList.containsKey(patronId)) {
            System.out.println(patron.getName() + " is already on the waitlist for this book.");
            return;
        }

        PatronNotificationObserver observer = new PatronNotificationObserver(patronId, patron.getName());
        addObserver(isbn, patronId, observer);

        logger.info("Reservation: " + patron.getName() + " reserved '" + book.getTitle() + "'");
        System.out.println(patron.getName() + " added to waitlist for '" + book.getTitle() + "'");
    }

    // ---- Query helpers ----

    public List<LoanRecord> getActiveLoans() {
        List<LoanRecord> active = new ArrayList<>();
        for (LoanRecord record : allLoanRecords) {
            if (!record.isReturned()) {
                active.add(record);
            }
        }
        return active;
    }

    public List<LoanRecord> getLoanHistoryForPatron(int patronId) {
        List<LoanRecord> result = new ArrayList<>();
        for (LoanRecord record : allLoanRecords) {
            if (record.getPatronId() == patronId) {
                result.add(record);
            }
        }
        return result;
    }

    /** True if the patron currently has at least one unreturned book. */
    public boolean hasActiveLoans(int patronId) {
        for (LoanRecord record : allLoanRecords) {
            if (record.getPatronId() == patronId && !record.isReturned()) {
                return true;
            }
        }
        return false;
    }

    /** True if the book with the given ISBN is currently checked out. */
    public boolean isBookCheckedOut(String isbn) {
        for (LoanRecord record : allLoanRecords) {
            if (record.getIsbn().equals(isbn) && !record.isReturned()) {
                return true;
            }
        }
        return false;
    }

    // ---- LibrarySubject (Observer pattern) ----

    @Override
    public void addObserver(String isbn, int patronId, LibraryObserver observer) {
        reservations.computeIfAbsent(isbn, k -> new LinkedHashMap<>()).put(patronId, observer);
    }

    @Override
    public void removeObserver(String isbn, int patronId) {
        LinkedHashMap<Integer, LibraryObserver> waitList = reservations.get(isbn);
        if (waitList != null) {
            waitList.remove(patronId);
            if (waitList.isEmpty()) {
                reservations.remove(isbn);
            }
        }
    }

    /**
     * Notifies and dequeues the first (longest-waiting) observer for this ISBN.
     * Only one patron is notified per return — they get first pick before others are informed.
     */
    @Override
    public void notifyNextObserver(String isbn, String message) {
        LinkedHashMap<Integer, LibraryObserver> waitList = reservations.get(isbn);
        if (waitList == null || waitList.isEmpty()) {
            return;
        }
        Map.Entry<Integer, LibraryObserver> next = waitList.entrySet().iterator().next();
        waitList.remove(next.getKey());
        if (waitList.isEmpty()) {
            reservations.remove(isbn);
        }
        logger.info("Notifying patron " + next.getKey() + " that ISBN " + isbn + " is available");
        next.getValue().update(message);
    }

    // ---- Private helpers ----

    private LoanRecord findActiveRecord(String isbn, int patronId) {
        for (LoanRecord record : allLoanRecords) {
            if (record.getIsbn().equals(isbn)
                    && record.getPatronId() == patronId
                    && !record.isReturned()) {
                return record;
            }
        }
        return null;
    }
}
