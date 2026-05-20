package com.example.studentproject.controller;

import com.example.studentproject.entity.Assignment;
import com.example.studentproject.service.AssignmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin("*")
@RestController
@RequestMapping("/assignments")
public class AssignmentController {

    @Autowired
    private AssignmentService assignmentService;

    @GetMapping
    public List<Assignment> getAllAssignments() {
        return assignmentService.getAllAssignments();
    }

    @PostMapping("/{studentId}/{courseId}/{teacherId}")
    public Assignment createAssignment(
            @PathVariable Long studentId,
            @PathVariable Long courseId,
            @PathVariable Long teacherId
    ) {
        return assignmentService.createAssignment(studentId, courseId, teacherId);
    }

    @GetMapping("/student/{studentId}")
    public List<Assignment> getAssignmentsByStudent(@PathVariable Long studentId) {
        return assignmentService.getAssignmentsByStudent(studentId);
    }

    @GetMapping("/teacher/{teacherId}")
    public List<Assignment> getAssignmentsByTeacher(@PathVariable Long teacherId) {
        return assignmentService.getAssignmentsByTeacher(teacherId);
    }

    @GetMapping("/course/{courseId}")
    public List<Assignment> getAssignmentsByCourse(@PathVariable Long courseId) {
        return assignmentService.getAssignmentsByCourse(courseId);
    }

    @PutMapping("/{id}")
    public Assignment updateAssignment(
            @PathVariable Long id,
            @RequestBody Assignment assignment
    ) {
        return assignmentService.updateAssignment(id, assignment);
    }

    @DeleteMapping("/{id}")
    public void deleteAssignment(@PathVariable Long id) {
        assignmentService.deleteAssignment(id);
    }

    @GetMapping("/check/{studentId}/{courseId}")
    public boolean isEnrolled(
            @PathVariable Long studentId,
            @PathVariable Long courseId
    ) {
        return assignmentService.isStudentEnrolledInCourse(studentId, courseId);
    }
}
