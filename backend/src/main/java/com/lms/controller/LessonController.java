package com.lms.controller;

import com.lms.entity.Lesson;
import com.lms.service.LessonService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(value = {"/lessons", "/api/lessons"})
@RequiredArgsConstructor
public class LessonController {
    
    private final LessonService lessonService;
    
    /**
     * POST /lessons?courseId={courseId} - Create a new lesson for a course
     */
    @PostMapping
    public ResponseEntity<Lesson> createLesson(
            @RequestParam Long courseId,
            @Valid @RequestBody Lesson lesson) {
        Lesson createdLesson = lessonService.addLesson(courseId, lesson);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdLesson);
    }
    
    /**
     * GET /lessons - Get all lessons
     */
    @GetMapping
    public ResponseEntity<List<Lesson>> getAllLessons() {
        List<Lesson> lessons = lessonService.getAllLessons();
        return ResponseEntity.ok(lessons);
    }
    
    /**
     * GET /lessons/{id} - Get lesson by ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<Lesson> getLessonById(@PathVariable Long id) {
        return lessonService.getLessonById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    /**
     * GET /lessons/course/{courseId} - Get lessons by course
     */
    @GetMapping("/course/{courseId}")
    public ResponseEntity<List<Lesson>> getLessonsByCourse(@PathVariable Long courseId) {
        List<Lesson> lessons = lessonService.getLessonsByCourse(courseId);
        return ResponseEntity.ok(lessons);
    }
    
    /**
     * PUT /lessons/{id} - Update a lesson
     */
    @PutMapping("/{id}")
    public ResponseEntity<Lesson> updateLesson(@PathVariable Long id, @Valid @RequestBody Lesson lesson) {
        Lesson updatedLesson = lessonService.updateLesson(id, lesson);
        return ResponseEntity.ok(updatedLesson);
    }
    
    /**
     * DELETE /lessons/{id} - Delete a lesson
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteLesson(@PathVariable Long id) {
        lessonService.deleteLesson(id);
        return ResponseEntity.noContent().build();
    }
}
