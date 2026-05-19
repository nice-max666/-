package com.example.app.service;

import com.example.app.entity.Notification;
import com.example.app.repository.NotificationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NotificationService {

    @Autowired
    private NotificationRepository notificationRepository;

    public Notification createNotification(String userId, String userType, String title, 
                                          String content, Long relatedId, String relatedType) {
        Notification notification = new Notification();
        notification.setUserId(userId);
        notification.setUserType(userType);
        notification.setTitle(title);
        notification.setContent(content);
        notification.setRelatedId(relatedId);
        notification.setRelatedType(relatedType);
        notification.setRead(false);
        
        return notificationRepository.save(notification);
    }

    public List<Notification> getNotifications(String userId, String userType) {
        return notificationRepository.findByUserIdAndUserTypeOrderByCreatedAtDesc(userId, userType);
    }

    public List<Notification> getUnreadNotifications(String userId, String userType) {
        return notificationRepository.findByUserIdAndUserTypeAndReadOrderByCreatedAtDesc(userId, userType, false);
    }

    public long getUnreadCount(String userId, String userType) {
        return notificationRepository.countByUserIdAndUserTypeAndRead(userId, userType, false);
    }

    public void markAsRead(Long notificationId) {
        Notification notification = notificationRepository.findById(notificationId).orElse(null);
        if (notification != null) {
            notification.setRead(true);
            notificationRepository.save(notification);
        }
    }

    public void markAllAsRead(String userId, String userType) {
        List<Notification> notifications = notificationRepository.findByUserIdAndUserTypeAndReadOrderByCreatedAtDesc(userId, userType, false);
        notifications.forEach(n -> n.setRead(true));
        notificationRepository.saveAll(notifications);
    }

    public void deleteNotification(Long notificationId) {
        notificationRepository.deleteById(notificationId);
    }

    public void deleteAllByUser(String userId, String userType) {
        notificationRepository.deleteByUserIdAndUserType(userId, userType);
    }
}