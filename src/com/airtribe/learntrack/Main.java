package com.airtribe.learntrack;

import com.airtribe.learntrack.constants.AppConstants;
import com.airtribe.learntrack.constants.MenuOptions;
import com.airtribe.learntrack.entity.Course;
import com.airtribe.learntrack.entity.Enrollment;
import com.airtribe.learntrack.entity.Student;
import com.airtribe.learntrack.exception.EntityNotFoundException;
import com.airtribe.learntrack.exception.InvalidInputException;
import com.airtribe.learntrack.repository.CourseRepository;
import com.airtribe.learntrack.repository.EnrollmentRepository;
import com.airtribe.learntrack.repository.StudentRepository;
import com.airtribe.learntrack.service.CourseService;
import com.airtribe.learntrack.service.EnrollmentService;
import com.airtribe.learntrack.service.StudentService;
import com.airtribe.learntrack.util.InputValidator;

import java.util.List;
import java.util.Scanner;

/**
 * LearnTrack console UI.
 * Responsibilities: display menus, read input, call services.
 */
public class Main {
    private final Scanner scanner;
    private final StudentService studentService;
    private final CourseService courseService;
    private final EnrollmentService enrollmentService;

    public Main(StudentService studentService,
                CourseService courseService,
                EnrollmentService enrollmentService) {
        this.scanner = new Scanner(System.in);
        this.studentService = studentService;
        this.courseService = courseService;
        this.enrollmentService = enrollmentService;
    }

    public static void main(String[] args) {
        StudentRepository studentRepository = new StudentRepository();
        CourseRepository courseRepository = new CourseRepository();
        EnrollmentRepository enrollmentRepository = new EnrollmentRepository();

        StudentService studentService = new StudentService(studentRepository);
        CourseService courseService = new CourseService(courseRepository);
        EnrollmentService enrollmentService = new EnrollmentService(
                enrollmentRepository, studentService, courseService);

        Main app = new Main(studentService, courseService, enrollmentService);
        app.run();
    }

    private void run() {
        System.out.println(AppConstants.SEPARATOR);
        System.out.println("  Welcome to " + AppConstants.APP_NAME
                + " v" + AppConstants.APP_VERSION);
        System.out.println("  Student & Course Management System");
        System.out.println(AppConstants.SEPARATOR);

        boolean running = true;
        while (running) {
            printMainMenu();
            try {
                int choice = readMenuChoice();
                switch (choice) {
                    case MenuOptions.STUDENT_MANAGEMENT:
                        handleStudentMenu();
                        break;
                    case MenuOptions.COURSE_MANAGEMENT:
                        handleCourseMenu();
                        break;
                    case MenuOptions.ENROLLMENT_MANAGEMENT:
                        handleEnrollmentMenu();
                        break;
                    case MenuOptions.EXIT:
                        running = false;
                        System.out.println("Goodbye!");
                        break;
                    default:
                        System.out.println("Invalid option. Please try again.");
                }
            } catch (InvalidInputException e) {
                System.out.println("Error: " + e.getMessage());
            } catch (Exception e) {
                System.out.println("Unexpected error: " + e.getMessage());
            }
        }
        scanner.close();
    }

    private void printMainMenu() {
        System.out.println();
        System.out.println("--- Main Menu ---");
        System.out.println("1. Student Management");
        System.out.println("2. Course Management");
        System.out.println("3. Enrollment Management");
        System.out.println("0. Exit");
        System.out.print("Enter choice: ");
    }

    // ---- Student menu ----

    private void handleStudentMenu() {
        boolean back = false;
        while (!back) {
            System.out.println();
            System.out.println("--- Student Management ---");
            System.out.println("1. Add new student");
            System.out.println("2. View all students");
            System.out.println("3. Search student by ID");
            System.out.println("4. Deactivate a student");
            System.out.println("0. Back to main menu");
            System.out.print("Enter choice: ");

            try {
                int choice = readMenuChoice();
                switch (choice) {
                    case MenuOptions.ADD_STUDENT:
                        addStudentFlow();
                        break;
                    case MenuOptions.VIEW_ALL_STUDENTS:
                        viewAllStudents();
                        break;
                    case MenuOptions.SEARCH_STUDENT:
                        searchStudentFlow();
                        break;
                    case MenuOptions.DEACTIVATE_STUDENT:
                        deactivateStudentFlow();
                        break;
                    case MenuOptions.BACK:
                        back = true;
                        break;
                    default:
                        System.out.println("Invalid option. Please try again.");
                }
            } catch (InvalidInputException | EntityNotFoundException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private void addStudentFlow() throws InvalidInputException {
        System.out.print("First name: ");
        String firstName = scanner.nextLine();
        System.out.print("Last name: ");
        String lastName = scanner.nextLine();
        System.out.print("Email (optional, press Enter to skip): ");
        String email = scanner.nextLine();
        System.out.print("Batch: ");
        String batch = scanner.nextLine();

        Student student;
        if (email == null || email.trim().isEmpty()) {
            student = studentService.addStudent(firstName, lastName, batch);
        } else {
            student = studentService.addStudent(firstName, lastName, email, batch);
        }
        System.out.println("Student added: " + student.getDisplayName()
                + " [ID=" + student.getId() + "]");
    }

    private void viewAllStudents() {
        List<Student> students = studentService.listStudents();
        if (students.isEmpty()) {
            System.out.println("No students found.");
            return;
        }
        System.out.println("--- All Students ---");
        for (Student student : students) {
            System.out.println(student);
        }
    }

    private void searchStudentFlow() throws InvalidInputException, EntityNotFoundException {
        System.out.print("Enter student ID: ");
        int id = InputValidator.parsePositiveInt(scanner.nextLine(), "Student ID");
        Student student = studentService.findStudentById(id);
        System.out.println("Found: " + student);
        System.out.println("Display name: " + student.getDisplayName());
    }

    private void deactivateStudentFlow() throws InvalidInputException, EntityNotFoundException {
        System.out.print("Enter student ID to deactivate: ");
        int id = InputValidator.parsePositiveInt(scanner.nextLine(), "Student ID");
        Student student = studentService.deactivateStudent(id);
        System.out.println("Student deactivated: " + student.getDisplayName());
    }

    // ---- Course menu ----

    private void handleCourseMenu() {
        boolean back = false;
        while (!back) {
            System.out.println();
            System.out.println("--- Course Management ---");
            System.out.println("1. Add new course");
            System.out.println("2. View all courses");
            System.out.println("3. Activate / Deactivate a course");
            System.out.println("0. Back to main menu");
            System.out.print("Enter choice: ");

            try {
                int choice = readMenuChoice();
                switch (choice) {
                    case MenuOptions.ADD_COURSE:
                        addCourseFlow();
                        break;
                    case MenuOptions.VIEW_ALL_COURSES:
                        viewAllCourses();
                        break;
                    case MenuOptions.TOGGLE_COURSE:
                        toggleCourseFlow();
                        break;
                    case MenuOptions.BACK:
                        back = true;
                        break;
                    default:
                        System.out.println("Invalid option. Please try again.");
                }
            } catch (InvalidInputException | EntityNotFoundException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private void addCourseFlow() throws InvalidInputException {
        System.out.print("Course name: ");
        String name = scanner.nextLine();
        System.out.print("Description: ");
        String description = scanner.nextLine();
        System.out.print("Duration (weeks): ");
        int weeks = InputValidator.parsePositiveInt(scanner.nextLine(), "Duration");

        Course course = courseService.addCourse(name, description, weeks);
        System.out.println("Course added: " + course.getCourseName()
                + " [ID=" + course.getId() + "]");
    }

    private void viewAllCourses() {
        List<Course> courses = courseService.listCourses();
        if (courses.isEmpty()) {
            System.out.println("No courses found.");
            return;
        }
        System.out.println("--- All Courses ---");
        for (Course course : courses) {
            System.out.println(course);
        }
    }

    private void toggleCourseFlow() throws InvalidInputException, EntityNotFoundException {
        System.out.print("Enter course ID: ");
        int id = InputValidator.parsePositiveInt(scanner.nextLine(), "Course ID");
        Course course = courseService.toggleCourseStatus(id);
        System.out.println("Course '" + course.getCourseName() + "' is now "
                + (course.isActive() ? "ACTIVE" : "INACTIVE") + ".");
    }

    // ---- Enrollment menu ----

    private void handleEnrollmentMenu() {
        boolean back = false;
        while (!back) {
            System.out.println();
            System.out.println("--- Enrollment Management ---");
            System.out.println("1. Enroll a student in a course");
            System.out.println("2. View enrollments for a student");
            System.out.println("3. Mark enrollment as COMPLETED");
            System.out.println("4. Mark enrollment as CANCELLED");
            System.out.println("0. Back to main menu");
            System.out.print("Enter choice: ");

            try {
                int choice = readMenuChoice();
                switch (choice) {
                    case MenuOptions.ENROLL_STUDENT:
                        enrollStudentFlow();
                        break;
                    case MenuOptions.VIEW_ENROLLMENTS:
                        viewEnrollmentsFlow();
                        break;
                    case MenuOptions.MARK_COMPLETED:
                        markEnrollmentFlow(true);
                        break;
                    case MenuOptions.MARK_CANCELLED:
                        markEnrollmentFlow(false);
                        break;
                    case MenuOptions.BACK:
                        back = true;
                        break;
                    default:
                        System.out.println("Invalid option. Please try again.");
                }
            } catch (InvalidInputException | EntityNotFoundException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private void enrollStudentFlow() throws InvalidInputException, EntityNotFoundException {
        System.out.print("Student ID: ");
        int studentId = InputValidator.parsePositiveInt(scanner.nextLine(), "Student ID");
        System.out.print("Course ID: ");
        int courseId = InputValidator.parsePositiveInt(scanner.nextLine(), "Course ID");

        Enrollment enrollment = enrollmentService.enrollStudent(studentId, courseId);
        System.out.println("Enrolled successfully: " + enrollment);
    }

    private void viewEnrollmentsFlow() throws InvalidInputException, EntityNotFoundException {
        System.out.print("Student ID: ");
        int studentId = InputValidator.parsePositiveInt(scanner.nextLine(), "Student ID");
        List<Enrollment> enrollments = enrollmentService.getEnrollmentsForStudent(studentId);
        if (enrollments.isEmpty()) {
            System.out.println("No enrollments for student " + studentId + ".");
            return;
        }
        System.out.println("--- Enrollments for student " + studentId + " ---");
        for (Enrollment enrollment : enrollments) {
            System.out.println(enrollment);
        }
    }

    private void markEnrollmentFlow(boolean completed)
            throws InvalidInputException, EntityNotFoundException {
        System.out.print("Enrollment ID: ");
        int id = InputValidator.parsePositiveInt(scanner.nextLine(), "Enrollment ID");
        Enrollment enrollment = completed
                ? enrollmentService.markCompleted(id)
                : enrollmentService.markCancelled(id);
        System.out.println("Enrollment updated: " + enrollment);
    }

    // ---- Helpers ----

    private int readMenuChoice() throws InvalidInputException {
        String input = scanner.nextLine();
        try {
            return Integer.parseInt(input.trim());
        } catch (NumberFormatException e) {
            throw new InvalidInputException("Please enter a valid number for the menu option.");
        }
    }
}
