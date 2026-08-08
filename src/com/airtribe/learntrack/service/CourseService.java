package com.airtribe.learntrack.service;

import com.airtribe.learntrack.entity.Course;
import com.airtribe.learntrack.exception.EntityNotFoundException;
import com.airtribe.learntrack.exception.InvalidInputException;
import com.airtribe.learntrack.repository.CourseRepository;
import com.airtribe.learntrack.util.IdGenerator;
import com.airtribe.learntrack.util.InputValidator;

import java.util.List;

/**
 * Business logic for course management.
 */
public class CourseService {
    private final CourseRepository courseRepository;

    public CourseService(CourseRepository courseRepository) {
        this.courseRepository = courseRepository;
    }

    public Course addCourse(String courseName, String description, int durationInWeeks)
            throws InvalidInputException {
        courseName = InputValidator.requireNonEmpty(courseName, "Course name");
        description = InputValidator.requireNonEmpty(description, "Description");
        if (durationInWeeks <= 0) {
            throw new InvalidInputException("Duration must be a positive number of weeks.");
        }

        Course course = new Course(
                IdGenerator.getNextCourseId(),
                courseName,
                description,
                durationInWeeks
        );
        courseRepository.save(course);
        return course;
    }

    public List<Course> listCourses() {
        return courseRepository.findAll();
    }

    public Course findCourseById(int id) throws EntityNotFoundException {
        Course course = courseRepository.findById(id);
        if (course == null) {
            throw new EntityNotFoundException("Course with ID " + id + " not found.");
        }
        return course;
    }

    public Course activateCourse(int id) throws EntityNotFoundException {
        Course course = findCourseById(id);
        course.setActive(true);
        return course;
    }

    public Course deactivateCourse(int id) throws EntityNotFoundException {
        Course course = findCourseById(id);
        course.setActive(false);
        return course;
    }

    /** Toggles active flag: activate if inactive, deactivate if active. */
    public Course toggleCourseStatus(int id) throws EntityNotFoundException {
        Course course = findCourseById(id);
        course.setActive(!course.isActive());
        return course;
    }
}
