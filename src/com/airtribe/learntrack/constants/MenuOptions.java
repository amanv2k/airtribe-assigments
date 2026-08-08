package com.airtribe.learntrack.constants;

/**
 * Numeric menu option constants for the console UI.
 */
public final class MenuOptions {
    // Main menu
    public static final int STUDENT_MANAGEMENT = 1;
    public static final int COURSE_MANAGEMENT = 2;
    public static final int ENROLLMENT_MANAGEMENT = 3;
    public static final int EXIT = 0;

    // Student submenu
    public static final int ADD_STUDENT = 1;
    public static final int VIEW_ALL_STUDENTS = 2;
    public static final int SEARCH_STUDENT = 3;
    public static final int DEACTIVATE_STUDENT = 4;
    public static final int BACK = 0;

    // Course submenu
    public static final int ADD_COURSE = 1;
    public static final int VIEW_ALL_COURSES = 2;
    public static final int TOGGLE_COURSE = 3;

    // Enrollment submenu
    public static final int ENROLL_STUDENT = 1;
    public static final int VIEW_ENROLLMENTS = 2;
    public static final int MARK_COMPLETED = 3;
    public static final int MARK_CANCELLED = 4;

    private MenuOptions() {
        // Constants class — prevent instantiation
    }
}
