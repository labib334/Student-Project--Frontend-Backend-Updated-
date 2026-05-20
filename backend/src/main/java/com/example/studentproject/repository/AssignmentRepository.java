package com.example.studentproject.repository;

import com.example.studentproject.entity.Assignment;
import com.example.studentproject.entity.Course;
import com.example.studentproject.entity.Student;
import com.example.studentproject.entity.Teacher;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AssignmentRepository extends JpaRepository<Assignment, Long> {
    List<Assignment> findByStudent(Student student);
    List<Assignment> findByTeacher(Teacher teacher);
    List<Assignment> findByCourse(Course course);
    List<Assignment> findByStudentAndCourse(Student student, Course course);
    Optional<Assignment> findByStudentIdAndCourseId(Long studentId, Long courseId);
}
