package com.airtribe.learntrack.service;

import com.airtribe.learntrack.entity.Enrollment;
import com.airtribe.learntrack.enums.EnrollmentStatus;
import com.airtribe.learntrack.exception.EntityNotFoundException;
import com.airtribe.learntrack.exception.InvalidInputException;
import com.airtribe.learntrack.repository.EnrollmentRepository;
import com.airtribe.learntrack.util.IdGenerator;

import java.util.List;

/**
 * Business logic for enrollments. Validates that student and course exist
 * before creating a link between them.
 */
public class EnrollmentService {
    private final EnrollmentRepository enrollmentRepository;
    private final StudentService studentService;
    private final CourseService courseService;

    public EnrollmentService(EnrollmentRepository enrollmentRepository,
                             StudentService studentService,
                             CourseService courseService) {
        this.enrollmentRepository = enrollmentRepository;
        this.studentService = studentService;
        this.courseService = courseService;
    }

    public Enrollment enrollStudent(int studentId, int courseId)
            throws EntityNotFoundException, InvalidInputException {
        // Ensure both entities exist (throws EntityNotFoundException if not)
        var student = studentService.findStudentById(studentId);
        var course = courseService.findCourseById(courseId);

        if (!student.isActive()) {
            throw new InvalidInputException("Cannot enroll: student is inactive.");
        }
        if (!course.isActive()) {
            throw new InvalidInputException("Cannot enroll: course is inactive.");
        }
        if (enrollmentRepository.existsByStudentAndCourse(studentId, courseId)) {
            throw new InvalidInputException(
                    "Student " + studentId + " is already enrolled in course " + courseId + ".");
        }

        Enrollment enrollment = new Enrollment(
                IdGenerator.getNextEnrollmentId(),
                studentId,
                courseId
        );
        enrollmentRepository.save(enrollment);
        return enrollment;
    }

    public List<Enrollment> getEnrollmentsForStudent(int studentId) throws EntityNotFoundException {
        studentService.findStudentById(studentId); // validate student exists
        return enrollmentRepository.findByStudentId(studentId);
    }

    public Enrollment markCompleted(int enrollmentId) throws EntityNotFoundException {
        return updateStatus(enrollmentId, EnrollmentStatus.COMPLETED);
    }

    public Enrollment markCancelled(int enrollmentId) throws EntityNotFoundException {
        return updateStatus(enrollmentId, EnrollmentStatus.CANCELLED);
    }

    private Enrollment updateStatus(int enrollmentId, EnrollmentStatus status)
            throws EntityNotFoundException {
        Enrollment enrollment = enrollmentRepository.findById(enrollmentId);
        if (enrollment == null) {
            throw new EntityNotFoundException("Enrollment with ID " + enrollmentId + " not found.");
        }
        enrollment.setStatus(status);
        return enrollment;
    }

    public List<Enrollment> listAllEnrollments() {
        return enrollmentRepository.findAll();
    }
}
