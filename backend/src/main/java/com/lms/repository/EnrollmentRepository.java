package com.lms.repository;

import com.lms.entity.Enrollment;
import com.lms.entity.Student;
import com.lms.entity.Course;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {
    
    // Find enrollments by student
    List<Enrollment> findByStudent(Student student);
    
    // Find enrollments by course
    List<Enrollment> findByCourse(Course course);
    
    // Find enrollment by student and course
    Optional<Enrollment> findByStudentAndCourse(Student student, Course course);
    
    // Check if enrollment exists by student and course
    boolean existsByStudentAndCourse(Student student, Course course);
    
    // Find enrollments by student ID
    List<Enrollment> findByStudentId(Long studentId);
    
    // Find enrollments by course ID
    List<Enrollment> findByCourseId(Long courseId);
    
    // Find enrollments by status
    List<Enrollment> findByStatus(Enrollment.EnrollmentStatus status);
    
    // Find enrollments by student and status
    List<Enrollment> findByStudentAndStatus(Student student, Enrollment.EnrollmentStatus status);
    
    // Find enrollments by course and status
    List<Enrollment> findByCourseAndStatus(Course course, Enrollment.EnrollmentStatus status);
    
    // Find enrollments enrolled after a specific date
    List<Enrollment> findByEnrollmentDateAfter(LocalDateTime date);
    
    // Find enrollments enrolled before a specific date
    List<Enrollment> findByEnrollmentDateBefore(LocalDateTime date);
    
    // Find enrollments by student ID and status
    List<Enrollment> findByStudentIdAndStatus(Long studentId, Enrollment.EnrollmentStatus status);
    
    // Find enrollments by course ID and status
    List<Enrollment> findByCourseIdAndStatus(Long courseId, Enrollment.EnrollmentStatus status);
    
    // Custom query to find completed enrollments for a student
    @Query("SELECT e FROM Enrollment e WHERE e.student.id = :studentId AND e.status = 'COMPLETED'")
    List<Enrollment> findCompletedEnrollmentsByStudentId(@Param("studentId") Long studentId);
    
    // Custom query to find active enrollments for a student
    @Query("SELECT e FROM Enrollment e WHERE e.student.id = :studentId AND e.status IN ('ENROLLED', 'IN_PROGRESS')")
    List<Enrollment> findActiveEnrollmentsByStudentId(@Param("studentId") Long studentId);
    
    // Count enrollments by course
    long countByCourse(Course course);
    
    // Count enrollments by student
    long countByStudent(Student student);
    
    // Count enrollments by status
    long countByStatus(Enrollment.EnrollmentStatus status);
}
