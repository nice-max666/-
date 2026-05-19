package com.example.app.controller;

import com.example.app.entity.Notification;
import com.example.app.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
@CrossOrigin(origins = "*")
public class NotificationController {

    @Autowired
    private NotificationService notificationService;

    @GetMapping
    public ResponseEntity<Map<String, Object>> getNotifications(
            @RequestParam String userId,
            @RequestParam String userType) {
        
        Map<String, Object> response = new HashMap<>();
        List<Notification> notifications = notificationService.getNotifications(userId, userType);
        
        response.put("code", 200);
        response.put("data", notifications);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/unread")
    public ResponseEntity<Map<String, Object>> getUnreadNotifications(
            @RequestParam String userId,
            @RequestParam String userType) {
        
        Map<String, Object> response = new HashMap<>();
        List<Notification> notifications = notificationService.getUnreadNotifications(userId, userType);
        
        response.put("code", 200);
        response.put("data", notifications);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/unread/count")
    public ResponseEntity<Map<String, Object>> getUnreadCount(
            @RequestParam String userId,
            @RequestParam String userType) {
        
        Map<String, Object> response = new HashMap<>();
        long count = notificationService.getUnreadCount(userId, userType);
        
        response.put("code", 200);
        response.put("data", count);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{notificationId}/read")
    public ResponseEntity<Map<String, Object>> markAsRead(@PathVariable Long notificationId) {
        Map<String, Object> response = new HashMap<>();
        
        notificationService.markAsRead(notificationId);
        response.put("code", 200);
        response.put("message", "已标记为已读");
        
        return ResponseEntity.ok(response);
    }

    @PutMapping("/all/read")
    public ResponseEntity<Map<String, Object>> markAllAsRead(
            @RequestParam String userId,
            @RequestParam String userType) {
        
        Map<String, Object> response = new HashMap<>();
        
        notificationService.markAllAsRead(userId, userType);
        response.put("code", 200);
        response.put("message", "已全部标记为已读");
        
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{notificationId}")
    public ResponseEntity<Map<String, Object>> deleteNotification(@PathVariable Long notificationId) {
        Map<String, Object> response = new HashMap<>();
        
        notificationService.deleteNotification(notificationId);
        response.put("code", 200);
        response.put("message", "删除成功");
        
        return ResponseEntity.ok(response);
    }
}