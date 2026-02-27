package com.lms.service;

import com.lms.entity.Course;
import com.lms.entity.Enrollment;
import com.lms.entity.Student;
import com.lms.repository.CourseRepository;
import com.lms.repository.EnrollmentRepository;
import com.lms.repository.StudentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Service class for managing enrollment operations.
 * Handles business logic for student course enrollment and status management.
 */
@Service
@Transactional
public class EnrollmentService {
    
    private final EnrollmentRepository enrollmentRepository;
    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;
    
    /**
     * Constructor-based dependency injection using @Autowired
     * @param enrollmentRepository The enrollment repository instance
     * @param studentRepository The student repository instance
     * @param courseRepository The course repository instance
     */
    @Autowired
    public EnrollmentService(EnrollmentRepository enrollmentRepository, 
                            StudentRepository studentRepository, 
                            CourseRepository courseRepository) {
        this.enrollmentRepository = enrollmentRepository;
        this.studentRepository = studentRepository;
        this.courseRepository = courseRepository;
    }
    
    /**
     * Retrieves all enrollments
     * @return List of all enrollments
     */
    public List<Enrollment> getAllEnrollments() {
        return enrollmentRepository.findAll();
    }
    
    /**
     * Finds an enrollment by ID
     * @param id The enrollment ID
     * @return Optional containing the enrollment if found
     */
    public Optional<Enrollment> getEnrollmentById(Long id) {
        return enrollmentRepository.findById(id);
    }
    
    /**
     * Retrieves all enrollments for a specific student
     * @param studentId The student ID
     * @return List of enrollments for the student
     */
    public List<Enrollment> getEnrollmentsByStudent(Long studentId) {
        return enrollmentRepository.findByStudentId(studentId);
    }
    
    /**
     * Retrieves all enrollments for a specific course
     * @param courseId The course ID
     * @return List of enrollments for the course
     */
    public List<Enrollment> getEnrollmentsByCourse(Long courseId) {
        return enrollmentRepository.findByCourseId(courseId);
    }
    
    /**
     * Enrolls a student in a course with validation
     * @param studentId The student ID
     * @param courseId The course ID
     * @return The created enrollment
     * @throws IllegalArgumentException if validation fails
     */
    public Enrollment enrollStudent(Long studentId, Long courseId) {
        // Validate student exists
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new IllegalArgumentException("Student not found with id: " + studentId));
        
        // Validate course exists
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new IllegalArgumentException("Course not found with id: " + courseId));
        
        // Check if student is already enrolled in this course
        if (enrollmentRepository.existsByStudentAndCourse(student, course)) {
            throw new IllegalArgumentException("Student is already enrolled in this course");
        }
        
        // Create new enrollment
        Enrollment enrollment = new Enrollment();
        enrollment.setStudent(student);
        enrollment.setCourse(course);
        enrollment.setStatus(Enrollment.EnrollmentStatus.ENROLLED);
        enrollment.setEnrollmentDate(LocalDateTime.now());
        
        return enrollmentRepository.save(enrollment);
    }
    
    /**
     * Updates the status of an enrollment
     * @param id The enrollment ID
     * @param status The new status
     * @return The updated enrollment
     * @throws IllegalArgumentException if enrollment not found
     */
    public Enrollment updateEnrollmentStatus(Long id, Enrollment.EnrollmentStatus status) {
        Enrollment enrollment = enrollmentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Enrollment not found with id: " + id));
        
        // Validate status transition
        validateStatusTransition(enrollment.getStatus(), status);
        
        enrollment.setStatus(status);
        
        // Set completion date when course is completed
        if (status == Enrollment.EnrollmentStatus.COMPLETED) {
            enrollment.setCompletionDate(LocalDateTime.now());
        }
        
        // Clear completion date if status changes from completed
        if (status == Enrollment.EnrollmentStatus.DROPPED || status == Enrollment.EnrollmentStatus.ENROLLED) {
            enrollment.setCompletionDate(null);
        }
        
        return enrollmentRepository.save(enrollment);
    }
    
    /**
     * Unenrolls a student from a course (drops the enrollment)
     * @param id The enrollment ID
     * @throws IllegalArgumentException if enrollment not found
     */
    public Enrollment dropCourse(Long id) {
        return updateEnrollmentStatus(id, Enrollment.EnrollmentStatus.DROPPED);
    }
    
    /**
     * Marks an enrollment as completed
     * @param id The enrollment ID
     * @return The updated enrollment
     * @throws IllegalArgumentException if enrollment not found
     */
    public Enrollment completeCourse(Long id) {
        return updateEnrollmentStatus(id, Enrollment.EnrollmentStatus.COMPLETED);
    }
    
    /**
     * Deletes an enrollment by ID
     * @param id The enrollment ID to delete
     * @throws IllegalArgumentException if enrollment not found
     */
    public void deleteEnrollment(Long id) {
        if (!enrollmentRepository.existsById(id)) {
            throw new IllegalArgumentException("Enrollment not found with id: " + id);
        }
        enrollmentRepository.deleteById(id);
    }
    
    /**
     * Validates enrollment status transitions
     * @param currentStatus The current status
     * @param newStatus The new status
     * @throws IllegalArgumentException if transition is invalid
     */
    private void validateStatusTransition(Enrollment.EnrollmentStatus currentStatus, 
                                         Enrollment.EnrollmentStatus newStatus) {
        // Cannot transition from DROPPED to any other status
        if (currentStatus == Enrollment.EnrollmentStatus.DROPPED) {
            throw new IllegalArgumentException("Cannot change status of a dropped enrollment");
        }
        
        // Cannot transition from COMPLETED to ENROLLED
        if (currentStatus == Enrollment.EnrollmentStatus.COMPLETED && 
            newStatus == Enrollment.EnrollmentStatus.ENROLLED) {
            throw new IllegalArgumentException("Cannot change completed enrollment back to enrolled");
        }
    }
    
    /**
     * Gets the count of enrollments for a specific student
     * @param studentId The student ID
     * @return Count of enrollments
     */
    public long getEnrollmentCountByStudent(Long studentId) {
        return enrollmentRepository.findByStudentId(studentId).size();
    }
    
    /**
     * Gets the count of students enrolled in a specific course
     * @param courseId The course ID
     * @return Count of enrollments
     */
    public long getEnrollmentCountByCourse(Long courseId) {
        return enrollmentRepository.findByCourseId(courseId).size();
    }
}
