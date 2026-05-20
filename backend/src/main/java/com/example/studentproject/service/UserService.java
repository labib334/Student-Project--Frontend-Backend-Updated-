package com.example.studentproject.service;

import com.example.studentproject.entity.Student;
import com.example.studentproject.entity.User;
import com.example.studentproject.repository.StudentRepository;
import com.example.studentproject.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepo;

    @Autowired
    private StudentRepository studentRepo;

    public User register(User user) {

        User saved = userRepo.save(user);

        if(user.getRole().equals("STUDENT")) {

            Student s = new Student();

            s.setName(user.getName());
            s.setEmail(user.getEmail());
            
            // হার্ডকোডেড ভ্যালু বাদ দিয়ে ফ্রন্টএন্ড থেকে আসা ডাইনামিক ডেটা সেট করা হলো
            s.setDepartment(user.getDepartment());
            s.setSemester(user.getSemester());
            s.setGender(user.getGender());
            s.setAge(user.getAge());
            
            s.setStatus("PENDING");

            long count = studentRepo.count() + 1;

            s.setStudentId("STU-2026-" + String.format("%04d", count));

            studentRepo.save(s);
        }

        return saved;
    }

    public User login(User user) {

        User dbUser = userRepo
                .findByEmail(user.getEmail())
                .orElseThrow(() ->
                        new RuntimeException("User Not Found"));

        if(!dbUser.getPassword()
                .equals(user.getPassword())) {

            throw new RuntimeException("Wrong Password");
        }

        return dbUser;
    }

    public List<User> allUsers() {
        return userRepo.findAll();
    }
}