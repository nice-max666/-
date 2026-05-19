package com.example.app.controller;

import com.example.app.dto.response.ApiResponse;
import com.example.app.entity.Student;
import com.example.app.service.StudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/students")
public class StudentController {
    
    @Autowired
    private StudentService studentService;

    @GetMapping
    public ApiResponse<List<Student>> getAllStudents() {
        return ApiResponse.success(studentService.getAllStudents());
    }

    @GetMapping("/{studentId}")
    public ApiResponse<Student> getStudentById(@PathVariable String studentId) {
        Student student = studentService.getStudentById(studentId);
        if (student != null) {
            return ApiResponse.success(student);
        }
        return ApiResponse.error(404, "学生不存在");
    }

    @PostMapping
    public ApiResponse<Student> createStudent(@RequestBody Student student) {
        return ApiResponse.success("创建成功", studentService.saveStudent(student));
    }

    @PutMapping("/{studentId}")
    public ApiResponse<Student> updateStudent(@PathVariable String studentId, @RequestBody Student student) {
        student.setStudentId(studentId);
        return ApiResponse.success("更新成功", studentService.saveStudent(student));
    }

    @DeleteMapping("/{studentId}")
    public ApiResponse<?> deleteStudent(@PathVariable String studentId) {
        studentService.deleteStudent(studentId);
        return ApiResponse.success("删除成功", null);
    }

    @PutMapping("/{studentId}/password")
    public ApiResponse<?> updatePassword(@PathVariable String studentId, @RequestBody Map<String, String> request) {
        String oldPassword = request.get("oldPassword");
        String newPassword = request.get("newPassword");
        
        boolean success = studentService.updatePassword(studentId, oldPassword, newPassword);
        if (success) {
            return ApiResponse.success("密码修改成功", null);
        }
        return ApiResponse.error(400, "原密码不正确");
    }
}