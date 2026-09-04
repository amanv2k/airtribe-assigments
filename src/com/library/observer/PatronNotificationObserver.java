package com.library.observer;

import java.util.logging.Logger;

/**
 * Concrete observer that notifies a patron when a reserved book becomes available.
 */
public class PatronNotificationObserver implements LibraryObserver {

    private static final Logger logger = Logger.getLogger(PatronNotificationObserver.class.getName());

    private int patronId;
    private String patronName;

    public PatronNotificationObserver(int patronId, String patronName) {
        this.patronId = patronId;
        this.patronName = patronName;
    }

    @Override
    public void update(String message) {
        // in a real system this would send an email or push notification
        logger.info("Notification for patron " + patronName + " (ID: " + patronId + "): " + message);
        System.out.println("[Notification] " + patronName + ": " + message);
    }

    public int getPatronId() {
        return patronId;
    }
}
