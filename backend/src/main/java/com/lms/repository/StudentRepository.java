package com.lms.repository;

import com.lms.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {
    
    // Find student by email
    Optional<Student> findByEmail(String email);
    
    // Find students by name containing ignore case
    List<Student> findByNameContainingIgnoreCase(String name);
    
    // Check if student exists by email
    boolean existsByEmail(String email);
    
    // Find students by phone
    Optional<Student> findByPhone(String phone);
    
    // Find students enrolled after a specific date
    List<Student> findByEnrollmentDateAfter(LocalDateTime date);
    
    // Find students enrolled before a specific date
    List<Student> findByEnrollmentDateBefore(LocalDateTime date);
    
    // Find students enrolled between dates
    List<Student> findByEnrollmentDateBetween(LocalDateTime startDate, LocalDateTime endDate);
    
    // Custom query to find students with enrollment count
    @Query("SELECT s FROM Student s WHERE SIZE(s.enrollments) > 0")
    List<Student> findStudentsWithEnrollments();
    
    // Find students by name (exact match, case insensitive)
    List<Student> findByNameIgnoreCase(String name);
    
    // Check if student exists by phone
    boolean existsByPhone(String phone);
}
