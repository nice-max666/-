package com.example.app.repository;

import com.example.app.entity.Announcement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AnnouncementRepository extends JpaRepository<Announcement, Long> {
    List<Announcement> findAllByOrderByTopDescCreatedAtDesc();
    List<Announcement> findByEssentialTrue();
}