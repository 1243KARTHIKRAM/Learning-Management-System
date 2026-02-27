package com.lms.service;

import com.lms.entity.Course;
import com.lms.repository.CourseRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Service class for managing course operations.
 * Handles business logic for course CRUD operations and creation validation.
 */
@Service
@Transactional
public class CourseService {
    
    private final CourseRepository courseRepository;
    
    /**
     * Constructor-based dependency injection using @Autowired
     * @param courseRepository The course repository instance
     */
    @Autowired
    public CourseService(CourseRepository courseRepository) {
        this.courseRepository = courseRepository;
    }
    
    /**
     * Retrieves all courses from the database
     * @return List of all courses
     */
    public List<Course> getAllCourses() {
        return courseRepository.findAll();
    }
    
    /**
     * Finds a course by its ID
     * @param id The course ID
     * @return Optional containing the course if found
     */
    public Optional<Course> getCourseById(Long id) {
        return courseRepository.findById(id);
    }
    
    /**
     * Finds all courses by a specific instructor
     * @param instructor The instructor name
     * @return List of courses by the instructor
     */
    public List<Course> getCoursesByInstructor(String instructor) {
        return courseRepository.findByInstructor(instructor);
    }
    
    /**
     * Searches courses by title (case-insensitive)
     * @param title The title to search for
     * @return List of matching courses
     */
    public List<Course> searchCoursesByTitle(String title) {
        return courseRepository.findByTitleContainingIgnoreCase(title);
    }
    
    /**
     * Creates a new course with validation
     * @param course The course to create
     * @return The created course
     * @throws IllegalArgumentException if validation fails
     */
    public Course createCourse(Course course) {
        // Validate course input
        validateCourseInput(course);
        
        // Check if course with same title already exists
        List<Course> existingCourses = courseRepository.findByTitleContainingIgnoreCase(course.getTitle());
        for (Course existing : existingCourses) {
            if (existing.getTitle().equalsIgnoreCase(course.getTitle())) {
                throw new IllegalArgumentException("A course with this title already exists");
            }
        }
        
        return courseRepository.save(course);
    }
    
    /**
     * Updates an existing course
     * @param id The course ID
     * @param courseDetails The updated course details
     * @return The updated course
     * @throws IllegalArgumentException if course not found
     */
    public Course updateCourse(Long id, Course courseDetails) {
        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Course not found with id: " + id));
        
        // Update fields if provided
        if (courseDetails.getTitle() != null && !courseDetails.getTitle().trim().isEmpty()) {
            // Check if new title conflicts with another course
            List<Course> existingCourses = courseRepository.findByTitleContainingIgnoreCase(courseDetails.getTitle());
            for (Course existing : existingCourses) {
                if (existing.getTitle().equalsIgnoreCase(courseDetails.getTitle()) && !existing.getId().equals(id)) {
                    throw new IllegalArgumentException("Title is already in use by another course");
                }
            }
            course.setTitle(courseDetails.getTitle());
        }
        
        if (courseDetails.getDescription() != null) {
            course.setDescription(courseDetails.getDescription());
        }
        
        if (courseDetails.getDurationHours() != null && courseDetails.getDurationHours() > 0) {
            course.setDurationHours(courseDetails.getDurationHours());
        }
        
        if (courseDetails.getInstructor() != null && !courseDetails.getInstructor().trim().isEmpty()) {
            course.setInstructor(courseDetails.getInstructor());
        }
        
        return courseRepository.save(course);
    }
    
    /**
     * Deletes a course by ID
     * @param id The course ID to delete
     * @throws IllegalArgumentException if course not found
     */
    public void deleteCourse(Long id) {
        if (!courseRepository.existsById(id)) {
            throw new IllegalArgumentException("Course not found with id: " + id);
        }
        courseRepository.deleteById(id);
    }
    
    /**
     * Validates course input data
     * @param course The course to validate
     * @throws IllegalArgumentException if validation fails
     */
    private void validateCourseInput(Course course) {
        if (course == null) {
            throw new IllegalArgumentException("Course cannot be null");
        }
        
        if (course.getTitle() == null || course.getTitle().trim().isEmpty()) {
            throw new IllegalArgumentException("Course title is required");
        }
        
        if (course.getTitle().length() > 200) {
            throw new IllegalArgumentException("Course title must not exceed 200 characters");
        }
        
        if (course.getInstructor() != null && course.getInstructor().length() > 100) {
            throw new IllegalArgumentException("Instructor name must not exceed 100 characters");
        }
        
        if (course.getDurationHours() != null && course.getDurationHours() < 0) {
            throw new IllegalArgumentException("Course duration must be positive");
        }
    }
}
