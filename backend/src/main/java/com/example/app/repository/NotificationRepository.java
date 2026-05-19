package com.example.app.repository;

import com.example.app.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findByUserIdAndUserTypeOrderByCreatedAtDesc(String userId, String userType);
    List<Notification> findByUserIdAndUserTypeAndReadOrderByCreatedAtDesc(String userId, String userType, Boolean read);
    long countByUserIdAndUserTypeAndRead(String userId, String userType, Boolean read);
    void deleteByUserIdAndUserType(String userId, String userType);
}