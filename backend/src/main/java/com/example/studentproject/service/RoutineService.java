package com.example.studentproject.service;

import com.example.studentproject.entity.*;
import com.example.studentproject.repository.RoutineRepository;
import com.example.studentproject.repository.RoutineSlotRepository;
import com.example.studentproject.repository.CourseRepository;
import com.example.studentproject.repository.TeacherRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

@Service
public class RoutineService {

    @Autowired
    private RoutineRepository routineRepository;

    @Autowired
    private RoutineSlotRepository routineSlotRepository;

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private TeacherRepository teacherRepository;

    // ==================== ROUTINE MANAGEMENT ====================

    // Create a new routine
    public Routine createRoutine(Routine routine) {
        routine.setCreatedDate(LocalDateTime.now());
        routine.setUpdatedDate(LocalDateTime.now());
        routine.setIsActive(true);
        return routineRepository.save(routine);
    }

    // Get all routines
    public List<Routine> getAllRoutines() {
        return routineRepository.findAll();
    }

    // Get routine by ID
    public Routine getRoutineById(Long id) {
        return routineRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Routine not found with id: " + id));
    }

    // Get routines by department
    public List<Routine> getRoutinesByDepartment(String department) {
        return routineRepository.findByDepartment(department);
    }

    // Update routine
    public Routine updateRoutine(Long id, Routine updatedRoutine) {
        Routine routine = getRoutineById(id);
        routine.setRoutineName(updatedRoutine.getRoutineName());
        routine.setSemester(updatedRoutine.getSemester());
        routine.setDepartment(updatedRoutine.getDepartment());
        routine.setAcademicYear(updatedRoutine.getAcademicYear());
        routine.setUpdatedDate(LocalDateTime.now());
        return routineRepository.save(routine);
    }

    // Delete routine
    public void deleteRoutine(Long id) {
        Routine routine = getRoutineById(id);
        routineRepository.delete(routine);
    }

    // Get active routines only
    public List<Routine> getActiveRoutines() {
        return routineRepository.findByIsActiveTrue();
    }

    // ==================== ROUTINE SLOT MANAGEMENT ====================

    // Create a new slot for a routine
    public RoutineSlot createSlot(Long routineId, RoutineSlot slot) {
        Routine routine = getRoutineById(routineId);
        slot.setRoutine(routine);
        slot.setStatus("UNASSIGNED");
        return routineSlotRepository.save(slot);
    }

    // Get all slots for a routine
    public List<RoutineSlot> getSlotsByRoutineId(Long routineId) {
        return routineSlotRepository.findByRoutineId(routineId);
    }

    // Get slots by day of week
    public List<RoutineSlot> getSlotsByDay(Long routineId, String dayOfWeek) {
        return routineSlotRepository.findByRoutineIdAndDayOfWeek(routineId, dayOfWeek);
    }

    // Assign course and teacher to a slot
    public RoutineSlot assignCourseToSlot(Long slotId, Long courseId, Long teacherId, String room) {
        RoutineSlot slot = routineSlotRepository.findById(slotId)
                .orElseThrow(() -> new RuntimeException("Slot not found with id: " + slotId));

        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Course not found with id: " + courseId));

        Teacher teacher = teacherRepository.findById(teacherId)
                .orElseThrow(() -> new RuntimeException("Teacher not found with id: " + teacherId));

        slot.setCourse(course);
        slot.setTeacher(teacher);
        slot.setRoom(room);
        slot.setStatus("ASSIGNED");

        return routineSlotRepository.save(slot);
    }

    // Unassign a slot (clear it)
    public RoutineSlot unassignSlot(Long slotId) {
        RoutineSlot slot = routineSlotRepository.findById(slotId)
                .orElseThrow(() -> new RuntimeException("Slot not found with id: " + slotId));

        slot.setCourse(null);
        slot.setTeacher(null);
        slot.setRoom(null);
        slot.setStatus("UNASSIGNED");

        return routineSlotRepository.save(slot);
    }

    // Update slot times
    public RoutineSlot updateSlotTime(Long slotId, java.time.LocalTime startTime, java.time.LocalTime endTime) {
        RoutineSlot slot = routineSlotRepository.findById(slotId)
                .orElseThrow(() -> new RuntimeException("Slot not found with id: " + slotId));

        slot.setStartTime(startTime);
        slot.setEndTime(endTime);

        return routineSlotRepository.save(slot);
    }

    // Get slot by ID
    public RoutineSlot getSlotById(Long slotId) {
        return routineSlotRepository.findById(slotId)
                .orElseThrow(() -> new RuntimeException("Slot not found with id: " + slotId));
    }

    // Delete a slot
    public void deleteSlot(Long slotId) {
        RoutineSlot slot = getSlotById(slotId);
        routineSlotRepository.delete(slot);
    }

    // Get slots by teacher
    public List<RoutineSlot> getSlotsByTeacher(Long teacherId) {
        return routineSlotRepository.findByTeacherId(teacherId);
    }

    // Get slots by course
    public List<RoutineSlot> getSlotsByCourse(Long courseId) {
        return routineSlotRepository.findByCourseId(courseId);
    }

    // Get unassigned slots
    public List<RoutineSlot> getUnassignedSlots() {
        return routineSlotRepository.findByStatus("UNASSIGNED");
    }
}
