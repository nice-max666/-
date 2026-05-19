package com.example.app.service.impl;

import com.example.app.entity.Teacher;
import com.example.app.repository.TeacherRepository;
import com.example.app.service.TeacherService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TeacherServiceImpl implements TeacherService {
    
    @Autowired
    private TeacherRepository teacherRepository;

    @Override
    public Teacher login(String teacherId, String password) {
        return teacherRepository.findByTeacherIdAndPassword(teacherId, password).orElse(null);
    }

    @Override
    public Teacher getTeacherById(String teacherId) {
        return teacherRepository.findById(teacherId).orElse(null);
    }

    @Override
    public List<Teacher> getAllTeachers() {
        return teacherRepository.findAll();
    }

    @Override
    public Teacher saveTeacher(Teacher teacher) {
        return teacherRepository.save(teacher);
    }

    @Override
    public void deleteTeacher(String teacherId) {
        teacherRepository.deleteById(teacherId);
    }

    @Override
    public boolean updatePassword(String teacherId, String oldPassword, String newPassword) {
        Teacher teacher = teacherRepository.findByTeacherIdAndPassword(teacherId, oldPassword).orElse(null);
        if (teacher != null) {
            teacher.setPassword(newPassword);
            teacherRepository.save(teacher);
            return true;
        }
        return false;
    }
}