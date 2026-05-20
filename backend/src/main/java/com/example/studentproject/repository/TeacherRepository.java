package com.example.studentproject.repository;

import com.example.studentproject.entity.Teacher;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TeacherRepository extends JpaRepository<Teacher, Long> {

    List<Teacher> findByDepartment(String department);

    Optional<Teacher> findByEmail(String email);

    List<Teacher> findByStatus(String status);
}