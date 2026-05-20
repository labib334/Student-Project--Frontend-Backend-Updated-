package com.example.studentproject.service;

import com.example.studentproject.entity.Teacher;
import com.example.studentproject.repository.TeacherRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TeacherService {

    @Autowired
    private TeacherRepository teacherRepo;

    public Teacher addTeacher(Teacher teacher) {

        long count = teacherRepo.count() + 1;

        teacher.setTeacherId(
                "TCH-2026-" +
                String.format("%04d", count)
        );

        if (teacher.getStatus() == null) {
            teacher.setStatus("ACTIVE");
        }

        return teacherRepo.save(teacher);
    }

    public List<Teacher> allTeachers() {
        return teacherRepo.findAll();
    }

    public Teacher updateTeacher(Long id,
                                 Teacher updated) {

        Teacher t = teacherRepo.findById(id)
                .orElseThrow();

        t.setName(updated.getName());
        t.setEmail(updated.getEmail());
        t.setDepartment(updated.getDepartment());
        t.setDesignation(updated.getDesignation());
        t.setSpecialization(updated.getSpecialization());
        if (updated.getStatus() != null) {
            t.setStatus(updated.getStatus());
        }

        return teacherRepo.save(t);
    }

    public void deleteTeacher(Long id) {
        teacherRepo.deleteById(id);
    }

    public List<Teacher> departmentTeachers(String dept) {
        return teacherRepo.findByDepartment(dept);
    }

    public Teacher getTeacherById(Long id) {
        return teacherRepo.findById(id).orElse(null);
    }

    public Teacher getTeacherByEmail(String email) {
        return teacherRepo.findByEmail(email).orElse(null);
    }

    public List<Teacher> getTeachersByStatus(String status) {
        return teacherRepo.findByStatus(status);
    }
}