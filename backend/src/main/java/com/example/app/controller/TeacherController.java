package com.example.app.controller;

import com.example.app.dto.response.ApiResponse;
import com.example.app.entity.Teacher;
import com.example.app.service.TeacherService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/teachers")
public class TeacherController {
    
    @Autowired
    private TeacherService teacherService;

    @GetMapping
    public ApiResponse<List<Teacher>> getAllTeachers() {
        return ApiResponse.success(teacherService.getAllTeachers());
    }

    @GetMapping("/{teacherId}")
    public ApiResponse<Teacher> getTeacherById(@PathVariable String teacherId) {
        Teacher teacher = teacherService.getTeacherById(teacherId);
        if (teacher != null) {
            return ApiResponse.success(teacher);
        }
        return ApiResponse.error(404, "教师不存在");
    }

    @PostMapping
    public ApiResponse<Teacher> createTeacher(@RequestBody Teacher teacher) {
        return ApiResponse.success("创建成功", teacherService.saveTeacher(teacher));
    }

    @PutMapping("/{teacherId}")
    public ApiResponse<Teacher> updateTeacher(@PathVariable String teacherId, @RequestBody Teacher teacher) {
        teacher.setTeacherId(teacherId);
        return ApiResponse.success("更新成功", teacherService.saveTeacher(teacher));
    }

    @DeleteMapping("/{teacherId}")
    public ApiResponse<?> deleteTeacher(@PathVariable String teacherId) {
        teacherService.deleteTeacher(teacherId);
        return ApiResponse.success("删除成功", null);
    }

    @PutMapping("/{teacherId}/password")
    public ApiResponse<?> updatePassword(@PathVariable String teacherId, @RequestBody Map<String, String> request) {
        String oldPassword = request.get("oldPassword");
        String newPassword = request.get("newPassword");
        
        boolean success = teacherService.updatePassword(teacherId, oldPassword, newPassword);
        if (success) {
            return ApiResponse.success("密码修改成功", null);
        }
        return ApiResponse.error(400, "原密码不正确");
    }
}