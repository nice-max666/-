package com.example.app.controller;

import com.example.app.dto.response.ApiResponse;
import com.example.app.entity.Announcement;
import com.example.app.service.AnnouncementService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/announcements")
@CrossOrigin(origins = "*")
public class AnnouncementController {

    @Autowired
    private AnnouncementService announcementService;

    @PostMapping
    public ApiResponse<?> create(@RequestBody Map<String, Object> request) {
        String title = (String) request.get("title");
        String content = (String) request.get("content");
        String publisherId = (String) request.get("publisherId");
        String publisherName = (String) request.get("publisherName");
        Boolean top = (Boolean) request.get("top");
        Boolean essential = (Boolean) request.get("essential");

        Announcement announcement = announcementService.create(title, content, publisherId, publisherName, top, essential);
        return ApiResponse.success("发布成功", announcement);
    }

    @GetMapping
    public ApiResponse<List<Announcement>> getAll() {
        return ApiResponse.success(announcementService.getAll());
    }

    @GetMapping("/essential")
    public ApiResponse<List<Announcement>> getEssential() {
        return ApiResponse.success(announcementService.getEssential());
    }

    @GetMapping("/{id}")
    public ApiResponse<Announcement> getById(@PathVariable Long id) {
        return ApiResponse.success(announcementService.getById(id));
    }

    @PutMapping("/{id}")
    public ApiResponse<?> update(@PathVariable Long id, @RequestBody Map<String, Object> request) {
        String title = (String) request.get("title");
        String content = (String) request.get("content");
        Boolean top = (Boolean) request.get("top");
        Boolean essential = (Boolean) request.get("essential");

        boolean success = announcementService.update(id, title, content, top, essential);
        if (success) {
            return ApiResponse.success("更新成功", null);
        }
        return ApiResponse.error(404, "公告不存在");
    }

    @DeleteMapping("/{id}")
    public ApiResponse<?> delete(@PathVariable Long id) {
        boolean success = announcementService.delete(id);
        if (success) {
            return ApiResponse.success("删除成功", null);
        }
        return ApiResponse.error(404, "公告不存在");
    }
}