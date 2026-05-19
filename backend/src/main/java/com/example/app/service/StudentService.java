package com.example.app.service;

import com.example.app.entity.Student;

import java.util.List;

public interface StudentService {
    Student login(String studentId, String password);
    Student getStudentById(String studentId);
    List<Student> getAllStudents();
    Student saveStudent(Student student);
    void deleteStudent(String studentId);
    boolean updatePassword(String studentId, String oldPassword, String newPassword);
}