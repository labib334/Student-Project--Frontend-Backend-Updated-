package com.example.studentproject.controller;

import com.example.studentproject.entity.Teacher;
import com.example.studentproject.service.TeacherService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin("*")
@RestController
@RequestMapping("/teachers")
public class TeacherController {

    @Autowired
    private TeacherService teacherService;

    @PostMapping
    public Teacher addTeacher(
            @RequestBody Teacher teacher
    ) {
        return teacherService.addTeacher(teacher);
    }

    @GetMapping
    public List<Teacher> allTeachers() {
        return teacherService.allTeachers();
    }

    @PutMapping("/{id}")
    public Teacher updateTeacher(
            @PathVariable Long id,
            @RequestBody Teacher teacher
    ) {
        return teacherService.updateTeacher(id, teacher);
    }

    @DeleteMapping("/{id}")
    public void deleteTeacher(
            @PathVariable Long id
    ) {
        teacherService.deleteTeacher(id);
    }

    @GetMapping("/department/{dept}")
    public List<Teacher> departmentTeachers(
            @PathVariable String dept
    ) {
        return teacherService.departmentTeachers(dept);
    }

    @GetMapping("/{id}")
    public Teacher getTeacherById(@PathVariable Long id) {
        return teacherService.getTeacherById(id);
    }

    @GetMapping("/email/{email}")
    public Teacher getTeacherByEmail(@PathVariable String email) {
        return teacherService.getTeacherByEmail(email);
    }

    @GetMapping("/status/{status}")
    public List<Teacher> getTeachersByStatus(@PathVariable String status) {
        return teacherService.getTeachersByStatus(status);
    }
}