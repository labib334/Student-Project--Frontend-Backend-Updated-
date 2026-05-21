package com.example.studentproject.repository;

import com.example.studentproject.entity.RoutineSlot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface RoutineSlotRepository extends JpaRepository<RoutineSlot, Long> {
    List<RoutineSlot> findByRoutineId(Long routineId);
    List<RoutineSlot> findByRoutineIdAndDayOfWeek(Long routineId, String dayOfWeek);
    List<RoutineSlot> findByTeacherId(Long teacherId);
    List<RoutineSlot> findByCourseId(Long courseId);
    List<RoutineSlot> findByStatus(String status);
}
