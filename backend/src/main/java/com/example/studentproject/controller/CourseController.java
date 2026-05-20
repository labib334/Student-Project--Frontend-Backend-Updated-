package com.example.studentproject.controller;

import com.example.studentproject.entity.Course;
import com.example.studentproject.service.CourseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin("*")
@RestController
@RequestMapping("/courses")
public class CourseController {

    @Autowired
    private CourseService courseService;

    @PostMapping("/{teacherId}")
    public Course addCourse(
            @RequestBody Course course,
            @PathVariable Long teacherId
    ) {
        return courseService.addCourse(
                course,
                teacherId
        );
    }

    @GetMapping
    public List<Course> allCourses() {
        return courseService.allCourses();
    }

    @PutMapping("/{id}")
    public Course updateCourse(
            @PathVariable Long id,
            @RequestBody Course course
    ) {
        return courseService.updateCourse(id, course);
    }

    @DeleteMapping("/{id}")
    public void deleteCourse(
            @PathVariable Long id
    ) {
        courseService.deleteCourse(id);
    }

    @GetMapping("/department/{dept}")
    public List<Course> departmentCourses(
            @PathVariable String dept
    ) {
        return courseService.departmentCourses(dept);
    }

    @GetMapping("/{id}")
    public Course getCourseById(@PathVariable Long id) {
        return courseService.getCourseById(id);
    }
}