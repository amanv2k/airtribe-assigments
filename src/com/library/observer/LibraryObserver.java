package com.library.observer;

/**
 * Observer interface - part of the Observer design pattern.
 * Any class that wants to receive library notifications implements this.
 */
public interface LibraryObserver {
    void update(String message);
}
