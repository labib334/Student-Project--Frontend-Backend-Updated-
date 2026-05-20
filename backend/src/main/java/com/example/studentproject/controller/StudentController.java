package com.example.studentproject.controller;

import com.example.studentproject.entity.Student;
import com.example.studentproject.service.StudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin("*")
@RestController
@RequestMapping("/students")
public class StudentController {

    @Autowired
    private StudentService studentService;

    @GetMapping
    public List<Student> allStudents() {
        return studentService.getAllStudents();
    }

    @PostMapping
    public Student createStudent(@RequestBody Student student) {
        return studentService.createStudent(student);
    }

    @PutMapping("/{id}")
    public Student updateStudent(
            @PathVariable Long id,
            @RequestBody Student student
    ) {
        return studentService.updateStudent(id, student);
    }

    @DeleteMapping("/{id}")
    public void deleteStudent(@PathVariable Long id) {
        studentService.deleteStudent(id);
    }

    @PutMapping("/approve/{id}")
    public Student approveStudent(@PathVariable Long id) {
        return studentService.approveStudent(id);
    }

    @GetMapping("/department/{dept}")
    public List<Student> departmentStudents(
            @PathVariable String dept
    ) {
        return studentService.departmentStudents(dept);
    }

    @GetMapping("/status/pending")
    public List<Student> getPendingStudents() {
        return studentService.getPendingStudents();
    }

    @GetMapping("/email/{email}")
    public Student getStudentByEmail(@PathVariable String email) {
        return studentService.getStudentByEmail(email);
    }

    @PostMapping("/{studentId}/assign/{courseId}")
    public Student assignCourse(
            @PathVariable Long studentId,
            @PathVariable Long courseId
    ) {
        return studentService.assignCourse(
                studentId,
                courseId
        );
    }
}