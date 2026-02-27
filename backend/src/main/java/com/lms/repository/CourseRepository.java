package com.lms.repository;

import com.lms.entity.Course;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface CourseRepository extends JpaRepository<Course, Long> {
    
    // Find courses by instructor
    List<Course> findByInstructor(String instructor);
    
    // Find courses by title containing ignore case
    List<Course> findByTitleContainingIgnoreCase(String title);
    
    // Find courses by duration hours
    List<Course> findByDurationHours(Integer durationHours);
    
    // Find courses with duration greater than specified hours
    List<Course> findByDurationHoursGreaterThan(Integer durationHours);
    
    // Find courses with duration less than specified hours
    List<Course> findByDurationHoursLessThan(Integer durationHours);
    
    // Find courses created after a specific date
    List<Course> findByCreatedAtAfter(LocalDateTime date);
    
    // Find courses created before a specific date
    List<Course> findByCreatedAtBefore(LocalDateTime date);
    
    // Custom query to find courses with enrollment count
    @Query("SELECT c FROM Course c WHERE SIZE(c.enrollments) > 0")
    List<Course> findCoursesWithEnrollments();
    
    // Find courses by instructor containing ignore case
    List<Course> findByInstructorContainingIgnoreCase(String instructor);
    
    // Custom query to count enrollments for a course
    @Query("SELECT COUNT(e) FROM Enrollment e WHERE e.course.id = :courseId")
    long countEnrollmentsByCourseId(@Param("courseId") Long courseId);
    
    // Find courses ordered by title
    List<Course> findAllByOrderByTitleAsc();
    
    // Find courses ordered by created date
    List<Course> findAllByOrderByCreatedAtDesc();
}
