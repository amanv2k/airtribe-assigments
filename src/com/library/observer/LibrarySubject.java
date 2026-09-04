package com.library.observer;

/**
 * Subject interface for the Observer pattern.
 * Scoped per ISBN so observers receive events only for the specific book they are waiting on.
 * LendingService implements this to manage reservation notifications.
 */
public interface LibrarySubject {
    void addObserver(String isbn, int patronId, LibraryObserver observer);
    void removeObserver(String isbn, int patronId);
    void notifyNextObserver(String isbn, String message);
}
