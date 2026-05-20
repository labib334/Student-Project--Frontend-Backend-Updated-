package com.example.studentproject.service;

import com.example.studentproject.entity.Assignment;
import com.example.studentproject.entity.Course;
import com.example.studentproject.entity.Student;
import com.example.studentproject.entity.Teacher;
import com.example.studentproject.repository.AssignmentRepository;
import com.example.studentproject.repository.CourseRepository;
import com.example.studentproject.repository.StudentRepository;
import com.example.studentproject.repository.TeacherRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AssignmentService {

    @Autowired
    private AssignmentRepository assignmentRepo;

    @Autowired
    private StudentRepository studentRepo;

    @Autowired
    private CourseRepository courseRepo;

    @Autowired
    private TeacherRepository teacherRepo;

    @Transactional
    public Assignment createAssignment(Long studentId, Long courseId, Long teacherId) {
        Student student = studentRepo.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found"));
        Course course = courseRepo.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Course not found"));
        Teacher teacher = teacherRepo.findById(teacherId)
                .orElseThrow(() -> new RuntimeException("Teacher not found"));

        // already enrolled check
        if (student.getCourses() != null && student.getCourses().contains(course)) {
            throw new RuntimeException("Student already enrolled");
        }

        // add course into student (Updates student_courses join table)
        student.getCourses().add(course);
        studentRepo.save(student);

        // create assignment
        Assignment assignment = new Assignment();
        assignment.setStudent(student);
        assignment.setCourse(course);
        assignment.setTeacher(teacher);
        assignment.setStatus("ACTIVE");

        return assignmentRepo.save(assignment);
    }

    public List<Assignment> getAllAssignments() {
        return assignmentRepo.findAll();
    }

    public List<Assignment> getAssignmentsByStudent(Long studentId) {
        Student student = studentRepo.findById(studentId).orElseThrow();
        return assignmentRepo.findByStudent(student);
    }

    public List<Assignment> getAssignmentsByTeacher(Long teacherId) {
        Teacher teacher = teacherRepo.findById(teacherId).orElseThrow();
        return assignmentRepo.findByTeacher(teacher);
    }

    public List<Assignment> getAssignmentsByCourse(Long courseId) {
        Course course = courseRepo.findById(courseId).orElseThrow();
        return assignmentRepo.findByCourse(course);
    }

    public Assignment updateAssignment(Long id, Assignment updated) {
        Assignment assignment = assignmentRepo.findById(id).orElseThrow();
        assignment.setStatus(updated.getStatus());
        return assignmentRepo.save(assignment);
    }

    public void deleteAssignment(Long id) {
        assignmentRepo.deleteById(id);
    }

    public boolean isStudentEnrolledInCourse(Long studentId, Long courseId) {
        return assignmentRepo.findByStudentIdAndCourseId(studentId, courseId).isPresent();
    }
}