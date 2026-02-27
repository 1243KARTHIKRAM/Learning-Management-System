package com.lms.repository;

import com.lms.entity.Lesson;
import com.lms.entity.Course;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LessonRepository extends JpaRepository<Lesson, Long> {
    
    // Find all lessons for a specific course
    List<Lesson> findByCourse(Course course);
    
    // Find all lessons for a specific course ID
    List<Lesson> findByCourseId(Long courseId);
    
    // Find lesson by title within a course
    Optional<Lesson> findByTitleAndCourse(String title, Course course);
    
    // Find lessons by title containing ignore case
    List<Lesson> findByTitleContainingIgnoreCase(String title);
    
    // Find lessons ordered by lesson order for a specific course
    List<Lesson> findByCourseIdOrderByOrderAsc(Long courseId);
    
    // Find lessons by video URL (for checking if video exists)
    Optional<Lesson> findByVideoUrl(String videoUrl);
    
    // Custom query to count lessons in a course
    @Query("SELECT COUNT(l) FROM Lesson l WHERE l.course.id = :courseId")
    long countByCourseId(@Param("courseId") Long courseId);
    
    // Find lessons with duration greater than specified minutes
    List<Lesson> findByDurationMinutesGreaterThan(Integer minutes);
    
    // Find lessons with duration less than specified minutes
    List<Lesson> findByDurationMinutesLessThan(Integer minutes);
}
