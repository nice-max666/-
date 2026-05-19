package com.example.app.service;

import com.example.app.entity.Teacher;

import java.util.List;

public interface TeacherService {
    Teacher login(String teacherId, String password);
    Teacher getTeacherById(String teacherId);
    List<Teacher> getAllTeachers();
    Teacher saveTeacher(Teacher teacher);
    void deleteTeacher(String teacherId);
    boolean updatePassword(String teacherId, String oldPassword, String newPassword);
}