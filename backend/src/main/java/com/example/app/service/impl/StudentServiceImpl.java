package com.example.app.service.impl;

import com.example.app.entity.Student;
import com.example.app.repository.StudentRepository;
import com.example.app.service.StudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StudentServiceImpl implements StudentService {
    
    @Autowired
    private StudentRepository studentRepository;

    @Override
    public Student login(String studentId, String password) {
        return studentRepository.findByStudentIdAndPassword(studentId, password).orElse(null);
    }

    @Override
    public Student getStudentById(String studentId) {
        return studentRepository.findById(studentId).orElse(null);
    }

    @Override
    public List<Student> getAllStudents() {
        return studentRepository.findAll();
    }

    @Override
    public Student saveStudent(Student student) {
        return studentRepository.save(student);
    }

    @Override
    public void deleteStudent(String studentId) {
        studentRepository.deleteById(studentId);
    }

    @Override
    public boolean updatePassword(String studentId, String oldPassword, String newPassword) {
        Student student = studentRepository.findByStudentIdAndPassword(studentId, oldPassword).orElse(null);
        if (student != null) {
            student.setPassword(newPassword);
            studentRepository.save(student);
            return true;
        }
        return false;
    }
}