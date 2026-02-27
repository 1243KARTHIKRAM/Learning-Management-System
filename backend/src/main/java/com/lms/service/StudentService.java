package com.lms.service;

import com.lms.entity.Student;
import com.lms.repository.StudentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Service class for managing student operations and user registration.
 * Handles business logic for student CRUD operations and registration validation.
 */
@Service
@Transactional
public class StudentService {
    
    private final StudentRepository studentRepository;
    
    /**
     * Constructor-based dependency injection using @Autowired
     * @param studentRepository The student repository instance
     */
    @Autowired
    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }
    
    /**
     * Retrieves all students from the database
     * @return List of all students
     */
    public List<Student> getAllStudents() {
        return studentRepository.findAll();
    }
    
    /**
     * Finds a student by their ID
     * @param id The student ID
     * @return Optional containing the student if found
     */
    public Optional<Student> getStudentById(Long id) {
        return studentRepository.findById(id);
    }
    
    /**
     * Finds a student by their email address
     * @param email The email address
     * @return Optional containing the student if found
     */
    public Optional<Student> getStudentByEmail(String email) {
        return studentRepository.findByEmail(email);
    }
    
    /**
     * Searches students by name (case-insensitive)
     * @param name The name to search for
     * @return List of matching students
     */
    public List<Student> searchStudentsByName(String name) {
        return studentRepository.findByNameContainingIgnoreCase(name);
    }
    
    /**
     * Registers a new student user with validation
     * @param student The student to register
     * @return The registered student
     * @throws IllegalArgumentException if email already exists or validation fails
     */
    public Student registerStudent(Student student) {
        // Validate student input
        validateStudentInput(student);
        
        // Check if email already exists
        if (studentRepository.existsByEmail(student.getEmail())) {
            throw new IllegalArgumentException("Email already exists: " + student.getEmail());
        }
        
        // Set default values for new registration
        if (student.getName() == null || student.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Student name is required");
        }
        
        return studentRepository.save(student);
    }
    
    /**
     * Creates a new student (alias for registerStudent)
     * @param student The student to create
     * @return The created student
     */
    public Student createStudent(Student student) {
        return registerStudent(student);
    }
    
    /**
     * Updates an existing student's information
     * @param id The student ID
     * @param studentDetails The updated student details
     * @return The updated student
     * @throws IllegalArgumentException if student not found
     */
    public Student updateStudent(Long id, Student studentDetails) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Student not found with id: " + id));
        
        // Validate input
        if (studentDetails.getName() != null && !studentDetails.getName().trim().isEmpty()) {
            student.setName(studentDetails.getName());
        }
        
        if (studentDetails.getEmail() != null && !studentDetails.getEmail().trim().isEmpty()) {
            // Check if new email conflicts with another student
            Optional<Student> existingStudent = studentRepository.findByEmail(studentDetails.getEmail());
            if (existingStudent.isPresent() && !existingStudent.get().getId().equals(id)) {
                throw new IllegalArgumentException("Email is already in use by another student");
            }
            student.setEmail(studentDetails.getEmail());
        }
        
        if (studentDetails.getPhone() != null) {
            student.setPhone(studentDetails.getPhone());
        }
        
        if (studentDetails.getAddress() != null) {
            student.setAddress(studentDetails.getAddress());
        }
        
        return studentRepository.save(student);
    }
    
    /**
     * Deletes a student by ID
     * @param id The student ID to delete
     * @throws IllegalArgumentException if student not found
     */
    public void deleteStudent(Long id) {
        if (!studentRepository.existsById(id)) {
            throw new IllegalArgumentException("Student not found with id: " + id);
        }
        studentRepository.deleteById(id);
    }
    
    /**
     * Validates student input data
     * @param student The student to validate
     * @throws IllegalArgumentException if validation fails
     */
    private void validateStudentInput(Student student) {
        if (student == null) {
            throw new IllegalArgumentException("Student cannot be null");
        }
        
        if (student.getEmail() == null || student.getEmail().trim().isEmpty()) {
            throw new IllegalArgumentException("Email is required");
        }
        
        // Validate email format
        if (!isValidEmail(student.getEmail())) {
            throw new IllegalArgumentException("Invalid email format");
        }
    }
    
    /**
     * Validates email format
     * @param email The email to validate
     * @return true if valid, false otherwise
     */
    private boolean isValidEmail(String email) {
        String emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
        return email.matches(emailRegex);
    }
}
