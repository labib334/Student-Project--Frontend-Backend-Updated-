package com.example.studentproject.repository;

import com.example.studentproject.entity.Routine;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface RoutineRepository extends JpaRepository<Routine, Long> {
    List<Routine> findByDepartment(String department);
    List<Routine> findByIsActiveTrue();
    List<Routine> findBySemesterAndDepartment(String semester, String department);
}
