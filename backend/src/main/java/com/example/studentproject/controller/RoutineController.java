package com.example.studentproject.controller;

import com.example.studentproject.entity.Routine;
import com.example.studentproject.entity.RoutineSlot;
import com.example.studentproject.service.RoutineService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.time.LocalTime;
import java.util.List;

@CrossOrigin("*")
@RestController
@RequestMapping("/routines")
public class RoutineController {

    @Autowired
    private RoutineService routineService;

    // ==================== ROUTINE ENDPOINTS ====================

    @PostMapping
    public Routine createRoutine(@RequestBody Routine routine) {
        return routineService.createRoutine(routine);
    }

    @GetMapping
    public List<Routine> getAllRoutines() {
        return routineService.getAllRoutines();
    }

    @GetMapping("/{id}")
    public Routine getRoutineById(@PathVariable Long id) {
        return routineService.getRoutineById(id);
    }

    @PutMapping("/{id}")
    public Routine updateRoutine(@PathVariable Long id, @RequestBody Routine routine) {
        return routineService.updateRoutine(id, routine);
    }

    @DeleteMapping("/{id}")
    public void deleteRoutine(@PathVariable Long id) {
        routineService.deleteRoutine(id);
    }

    @GetMapping("/department/{dept}")
    public List<Routine> getRoutinesByDepartment(@PathVariable String dept) {
        return routineService.getRoutinesByDepartment(dept);
    }

    @GetMapping("/active/all")
    public List<Routine> getActiveRoutines() {
        return routineService.getActiveRoutines();
    }

    // ==================== ROUTINE SLOT ENDPOINTS ====================

    @PostMapping("/{routineId}/slots")
    public RoutineSlot createSlot(
            @PathVariable Long routineId,
            @RequestBody RoutineSlot slot
    ) {
        return routineService.createSlot(routineId, slot);
    }

    @GetMapping("/{routineId}/slots")
    public List<RoutineSlot> getSlotsByRoutineId(@PathVariable Long routineId) {
        return routineService.getSlotsByRoutineId(routineId);
    }

    @GetMapping("/{routineId}/slots/day/{dayOfWeek}")
    public List<RoutineSlot> getSlotsByDay(
            @PathVariable Long routineId,
            @PathVariable String dayOfWeek
    ) {
        return routineService.getSlotsByDay(routineId, dayOfWeek);
    }

    @GetMapping("/slots/{slotId}")
    public RoutineSlot getSlotById(@PathVariable Long slotId) {
        return routineService.getSlotById(slotId);
    }

    @PutMapping("/slots/{slotId}/assign")
    public RoutineSlot assignCourseToSlot(
            @PathVariable Long slotId,
            @RequestParam Long courseId,
            @RequestParam Long teacherId,
            @RequestParam(required = false) String room
    ) {
        return routineService.assignCourseToSlot(slotId, courseId, teacherId, room);
    }

    @PutMapping("/slots/{slotId}/unassign")
    public RoutineSlot unassignSlot(@PathVariable Long slotId) {
        return routineService.unassignSlot(slotId);
    }

    @PutMapping("/slots/{slotId}/time")
    public RoutineSlot updateSlotTime(
            @PathVariable Long slotId,
            @RequestParam String startTime,
            @RequestParam String endTime
    ) {
        LocalTime start = LocalTime.parse(startTime);
        LocalTime end = LocalTime.parse(endTime);
        return routineService.updateSlotTime(slotId, start, end);
    }

    @DeleteMapping("/slots/{slotId}")
    public void deleteSlot(@PathVariable Long slotId) {
        routineService.deleteSlot(slotId);
    }

    @GetMapping("/slots/teacher/{teacherId}")
    public List<RoutineSlot> getSlotsByTeacher(@PathVariable Long teacherId) {
        return routineService.getSlotsByTeacher(teacherId);
    }

    @GetMapping("/slots/course/{courseId}")
    public List<RoutineSlot> getSlotsByCourse(@PathVariable Long courseId) {
        return routineService.getSlotsByCourse(courseId);
    }

    @GetMapping("/slots/unassigned/all")
    public List<RoutineSlot> getUnassignedSlots() {
        return routineService.getUnassignedSlots();
    }
}
