package com.airtribe.learntrack.util;

/**
 * Generates unique IDs using static counters.
 * Static members belong to the class, so all callers share the same sequence.
 */
public final class IdGenerator {
    private static int studentIdCounter = 1;
    private static int courseIdCounter = 1;
    private static int enrollmentIdCounter = 1;
    private static int trainerIdCounter = 1;

    private IdGenerator() {
        // Utility class — prevent instantiation
    }

    public static int getNextStudentId() {
        return studentIdCounter++;
    }

    public static int getNextCourseId() {
        return courseIdCounter++;
    }

    public static int getNextEnrollmentId() {
        return enrollmentIdCounter++;
    }

    public static int getNextTrainerId() {
        return trainerIdCounter++;
    }
}
