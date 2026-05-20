package com.example.studentproject.service;

import com.example.studentproject.entity.Course;
import com.example.studentproject.entity.Teacher;
import com.example.studentproject.repository.CourseRepository;
import com.example.studentproject.repository.TeacherRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CourseService {

    @Autowired
    private CourseRepository courseRepo;

    @Autowired
    private TeacherRepository teacherRepo;

    public Course addCourse(Course course,
                            Long teacherId) {

        Teacher teacher = teacherRepo
                .findById(teacherId)
                .orElseThrow();

        course.setTeacher(teacher);

        return courseRepo.save(course);
    }

    public List<Course> allCourses() {
        return courseRepo.findAll();
    }

    public Course updateCourse(Long id,
                               Course updated) {

        Course c = courseRepo.findById(id)
                .orElseThrow();

        c.setCourseCode(updated.getCourseCode());
        c.setTitle(updated.getTitle());
        c.setDescription(updated.getDescription());
        c.setCredits(updated.getCredits());
        c.setDepartment(updated.getDepartment());
        c.setCapacity(updated.getCapacity());
        c.setSchedule(updated.getSchedule());

        return courseRepo.save(c);
    }

    public void deleteCourse(Long id) {
        courseRepo.deleteById(id);
    }

    public List<Course> departmentCourses(String dept) {
        return courseRepo.findByDepartment(dept);
    }

    public Course getCourseById(Long id) {
        return courseRepo.findById(id).orElse(null);
    }
}