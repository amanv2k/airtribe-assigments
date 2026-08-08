package com.airtribe.learntrack.service;

import com.airtribe.learntrack.entity.Student;
import com.airtribe.learntrack.exception.EntityNotFoundException;
import com.airtribe.learntrack.exception.InvalidInputException;
import com.airtribe.learntrack.repository.StudentRepository;
import com.airtribe.learntrack.util.IdGenerator;
import com.airtribe.learntrack.util.InputValidator;

import java.util.List;

/**
 * Business logic for student management.
 */
public class StudentService {
    private final StudentRepository studentRepository;

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    public Student addStudent(String firstName, String lastName, String email, String batch)
            throws InvalidInputException {
        firstName = InputValidator.requireNonEmpty(firstName, "First name");
        lastName = InputValidator.requireNonEmpty(lastName, "Last name");
        batch = InputValidator.requireNonEmpty(batch, "Batch");

        if (email != null && !email.trim().isEmpty() && !InputValidator.isValidEmail(email)) {
            throw new InvalidInputException("Email format looks invalid.");
        }

        int id = IdGenerator.getNextStudentId();
        Student student;
        if (email == null || email.trim().isEmpty()) {
            student = new Student(id, firstName, lastName, batch);
        } else {
            student = new Student(id, firstName, lastName, email.trim(), batch);
        }
        studentRepository.save(student);
        return student;
    }

    /** Method overloading: add student without email. */
    public Student addStudent(String firstName, String lastName, String batch)
            throws InvalidInputException {
        return addStudent(firstName, lastName, null, batch);
    }

    public List<Student> listStudents() {
        return studentRepository.findAll();
    }

    public Student findStudentById(int id) throws EntityNotFoundException {
        Student student = studentRepository.findById(id);
        if (student == null) {
            throw new EntityNotFoundException("Student with ID " + id + " not found.");
        }
        return student;
    }

    public Student deactivateStudent(int id) throws EntityNotFoundException {
        Student student = findStudentById(id);
        student.setActive(false);
        return student;
    }

    public Student updateStudent(int id, String firstName, String lastName, String email, String batch)
            throws EntityNotFoundException, InvalidInputException {
        Student student = findStudentById(id);
        if (firstName != null && !firstName.trim().isEmpty()) {
            student.setFirstName(firstName.trim());
        }
        if (lastName != null && !lastName.trim().isEmpty()) {
            student.setLastName(lastName.trim());
        }
        if (email != null && !email.trim().isEmpty()) {
            if (!InputValidator.isValidEmail(email)) {
                throw new InvalidInputException("Email format looks invalid.");
            }
            student.setEmail(email.trim());
        }
        if (batch != null && !batch.trim().isEmpty()) {
            student.setBatch(batch.trim());
        }
        return student;
    }

    public void removeStudent(int id) throws EntityNotFoundException {
        // Soft-remove: deactivate instead of deleting from the list
        deactivateStudent(id);
    }
}
