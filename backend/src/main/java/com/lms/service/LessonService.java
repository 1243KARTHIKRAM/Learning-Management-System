package com.lms.service;

import com.lms.entity.Course;
import com.lms.entity.Lesson;
import com.lms.repository.CourseRepository;
import com.lms.repository.LessonRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Service class for managing lesson operations.
 * Handles business logic for lesson CRUD operations within courses.
 */
@Service
@Transactional
public class LessonService {
    
    private final LessonRepository lessonRepository;
    private final CourseRepository courseRepository;
    
    /**
     * Constructor-based dependency injection using @Autowired
     * @param lessonRepository The lesson repository instance
     * @param courseRepository The course repository instance
     */
    @Autowired
    public LessonService(LessonRepository lessonRepository, CourseRepository courseRepository) {
        this.lessonRepository = lessonRepository;
        this.courseRepository = courseRepository;
    }
    
    /**
     * Retrieves all lessons
     * @return List of all lessons
     */
    public List<Lesson> getAllLessons() {
        return lessonRepository.findAll();
    }
    
    /**
     * Finds a lesson by its ID
     * @param id The lesson ID
     * @return Optional containing the lesson if found
     */
    public Optional<Lesson> getLessonById(Long id) {
        return lessonRepository.findById(id);
    }
    
    /**
     * Retrieves all lessons for a specific course
     * @param courseId The course ID
     * @return List of lessons in the course
     */
    public List<Lesson> getLessonsByCourse(Long courseId) {
        return lessonRepository.findByCourseId(courseId);
    }
    
    /**
     * Retrieves lessons for a course ordered by lesson order
     * @param courseId The course ID
     * @return List of lessons in order
     */
    public List<Lesson> getLessonsByCourseOrdered(Long courseId) {
        return lessonRepository.findByCourseIdOrderByOrderAsc(courseId);
    }
    
    /**
     * Searches lessons by title (case-insensitive)
     * @param title The title to search for
     * @return List of matching lessons
     */
    public List<Lesson> searchLessonsByTitle(String title) {
        return lessonRepository.findByTitleContainingIgnoreCase(title);
    }
    
    /**
     * Adds a new lesson to a course
     * @param courseId The course ID
     * @param lesson The lesson to add
     * @return The created lesson
     * @throws IllegalArgumentException if validation fails
     */
    public Lesson addLesson(Long courseId, Lesson lesson) {
        // Validate course exists
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new IllegalArgumentException("Course not found with id: " + courseId));
        
        // Validate lesson input
        validateLessonInput(lesson);
        
        // Check if lesson title already exists in the course
        Optional<Lesson> existingLesson = lessonRepository.findByTitleAndCourse(lesson.getTitle(), course);
        if (existingLesson.isPresent()) {
            throw new IllegalArgumentException("A lesson with this title already exists in the course");
        }
        
        // Check for duplicate video URL if provided
        if (lesson.getVideoUrl() != null && !lesson.getVideoUrl().isEmpty()) {
            Optional<Lesson> existingVideoLesson = lessonRepository.findByVideoUrl(lesson.getVideoUrl());
            if (existingVideoLesson.isPresent()) {
                throw new IllegalArgumentException("A lesson with this video URL already exists");
            }
        }
        
        // Set the course for the lesson
        lesson.setCourse(course);
        
        // Auto-assign order if not provided
        if (lesson.getOrder() == null) {
            long lessonCount = lessonRepository.countByCourseId(courseId);
            lesson.setOrder((int) lessonCount + 1);
        }
        
        return lessonRepository.save(lesson);
    }
    
    /**
     * Updates an existing lesson
     * @param id The lesson ID
     * @param lessonDetails The updated lesson details
     * @return The updated lesson
     * @throws IllegalArgumentException if lesson not found
     */
    public Lesson updateLesson(Long id, Lesson lessonDetails) {
        Lesson lesson = lessonRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Lesson not found with id: " + id));
        
        // Update title if provided
        if (lessonDetails.getTitle() != null && !lessonDetails.getTitle().trim().isEmpty()) {
            // Check if new title conflicts with another lesson in the same course
            List<Lesson> courseLessons = lessonRepository.findByCourseId(lesson.getCourse().getId());
            for (Lesson existing : courseLessons) {
                if (existing.getTitle().equalsIgnoreCase(lessonDetails.getTitle()) && !existing.getId().equals(id)) {
                    throw new IllegalArgumentException("Title is already in use by another lesson in this course");
                }
            }
            lesson.setTitle(lessonDetails.getTitle());
        }
        
        // Update content if provided
        if (lessonDetails.getContent() != null) {
            lesson.setContent(lessonDetails.getContent());
        }
        
        // Update order if provided
        if (lessonDetails.getOrder() != null && lessonDetails.getOrder() > 0) {
            lesson.setOrder(lessonDetails.getOrder());
        }
        
        // Update video URL if provided
        if (lessonDetails.getVideoUrl() != null) {
            // Check for duplicate video URL if new URL is provided
            if (!lessonDetails.getVideoUrl().isEmpty()) {
                Optional<Lesson> existingVideoLesson = lessonRepository.findByVideoUrl(lessonDetails.getVideoUrl());
                if (existingVideoLesson.isPresent() && !existingVideoLesson.get().getId().equals(id)) {
                    throw new IllegalArgumentException("A lesson with this video URL already exists");
                }
            }
            lesson.setVideoUrl(lessonDetails.getVideoUrl());
        }
        
        // Update duration if provided
        if (lessonDetails.getDurationMinutes() != null && lessonDetails.getDurationMinutes() > 0) {
            lesson.setDurationMinutes(lessonDetails.getDurationMinutes());
        }
        
        return lessonRepository.save(lesson);
    }
    
    /**
     * Deletes a lesson by ID
     * @param id The lesson ID to delete
     * @throws IllegalArgumentException if lesson not found
     */
    public void deleteLesson(Long id) {
        if (!lessonRepository.existsById(id)) {
            throw new IllegalArgumentException("Lesson not found with id: " + id);
        }
        lessonRepository.deleteById(id);
    }
    
    /**
     * Gets the count of lessons in a course
     * @param courseId The course ID
     * @return Count of lessons
     */
    public long getLessonCountByCourse(Long courseId) {
        return lessonRepository.countByCourseId(courseId);
    }
    
    /**
     * Gets lessons with duration greater than specified minutes
     * @param minutes The minimum duration in minutes
     * @return List of lessons longer than specified duration
     */
    public List<Lesson> getLessonsLongerThan(Integer minutes) {
        return lessonRepository.findByDurationMinutesGreaterThan(minutes);
    }
    
    /**
     * Gets lessons with duration less than specified minutes
     * @param minutes The maximum duration in minutes
     * @return List of lessons shorter than specified duration
     */
    public List<Lesson> getLessonsShorterThan(Integer minutes) {
        return lessonRepository.findByDurationMinutesLessThan(minutes);
    }
    
    /**
     * Validates lesson input data
     * @param lesson The lesson to validate
     * @throws IllegalArgumentException if validation fails
     */
    private void validateLessonInput(Lesson lesson) {
        if (lesson == null) {
            throw new IllegalArgumentException("Lesson cannot be null");
        }
        
        if (lesson.getTitle() == null || lesson.getTitle().trim().isEmpty()) {
            throw new IllegalArgumentException("Lesson title is required");
        }
        
        if (lesson.getTitle().length() > 200) {
            throw new IllegalArgumentException("Lesson title must not exceed 200 characters");
        }
        
        if (lesson.getOrder() != null && lesson.getOrder() < 1) {
            throw new IllegalArgumentException("Lesson order must be a positive number");
        }
        
        if (lesson.getDurationMinutes() != null && lesson.getDurationMinutes() < 0) {
            throw new IllegalArgumentException("Duration cannot be negative");
        }
    }
}
