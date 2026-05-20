package com.example.studentproject.service;

import com.example.studentproject.entity.Course;
import com.example.studentproject.entity.Student;
import com.example.studentproject.repository.CourseRepository;
import com.example.studentproject.repository.StudentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;

@Service
public class StudentService {

    @Autowired
    private StudentRepository studentRepo;

    @Autowired
    private CourseRepository courseRepo;

    public List<Student> getAllStudents() {
        return studentRepo.findAll();
    }

    public Student createStudent(Student student) {
        if (student.getStatus() == null) {
            student.setStatus("PENDING");
        }
        return studentRepo.save(student);
    }

    public Student updateStudent(Long id, Student updated) {

        Student s = studentRepo.findById(id)
                .orElseThrow();

        s.setName(updated.getName());
        s.setEmail(updated.getEmail());
        s.setDepartment(updated.getDepartment());
        s.setSemester(updated.getSemester());
        s.setGender(updated.getGender());
        s.setAge(updated.getAge());
        s.setCgpa(updated.getCgpa());
        s.setCredits(updated.getCredits());
        if (updated.getStatus() != null) {
            s.setStatus(updated.getStatus());
        }

        return studentRepo.save(s);
    }

    public void deleteStudent(Long id) {
        studentRepo.deleteById(id);
    }

    public Student approveStudent(Long id) {

        Student s = studentRepo.findById(id)
                .orElseThrow();

        s.setStatus("ACTIVE");

        return studentRepo.save(s);
    }

    public List<Student> departmentStudents(String dept) {
        return studentRepo.findByDepartment(dept);
    }

    public List<Student> getPendingStudents() {
        return studentRepo.findByStatus("PENDING");
    }

    public Student getStudentByEmail(String email) {
        return studentRepo.findByEmail(email).orElse(null);
    }

    public Student getStudentById(Long id) {
        return studentRepo.findById(id).orElse(null);
    }

    public Student assignCourse(Long studentId,
                                Long courseId) {

        Student student = studentRepo.findById(studentId)
                .orElseThrow();

        Course course = courseRepo.findById(courseId)
                .orElseThrow();

        if(student.getCourses() == null) {
            student.setCourses(new HashSet<>());
        }

        student.getCourses().add(course);

        return studentRepo.save(student);
    }
}