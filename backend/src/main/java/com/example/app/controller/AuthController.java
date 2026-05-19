package com.example.app.controller;

import com.example.app.dto.request.LoginRequest;
import com.example.app.dto.response.ApiResponse;
import com.example.app.entity.Student;
import com.example.app.entity.Teacher;
import com.example.app.service.StudentService;
import com.example.app.service.TeacherService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    
    @Autowired
    private StudentService studentService;
    
    @Autowired
    private TeacherService teacherService;

    @PostMapping("/login")
    public ApiResponse<?> login(@RequestBody LoginRequest request) {
        if ("student".equals(request.getUserType())) {
            Student student = studentService.login(request.getUserId(), request.getPassword());
            if (student != null) {
                Map<String, Object> data = new HashMap<>();
                data.put("user", student);
                data.put("userType", "student");
                return ApiResponse.success("登录成功", data);
            }
        } else if ("teacher".equals(request.getUserType())) {
            Teacher teacher = teacherService.login(request.getUserId(), request.getPassword());
            if (teacher != null) {
                Map<String, Object> data = new HashMap<>();
                data.put("user", teacher);
                data.put("userType", "teacher");
                return ApiResponse.success("登录成功", data);
            }
        } else if ("admin".equals(request.getUserType())) {
            if ("admin".equals(request.getUserId()) && "admin123".equals(request.getPassword())) {
                Map<String, Object> data = new HashMap<>();
                Map<String, String> admin = new HashMap<>();
                admin.put("userId", "admin");
                admin.put("name", "管理员");
                data.put("user", admin);
                data.put("userType", "admin");
                return ApiResponse.success("登录成功", data);
            }
        }
        return ApiResponse.error(401, "用户名或密码错误");
    }
}