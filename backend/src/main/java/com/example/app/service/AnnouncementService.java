package com.example.app.service;

import com.example.app.entity.Announcement;
import com.example.app.repository.AnnouncementRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AnnouncementService {

    @Autowired
    private AnnouncementRepository announcementRepository;

    public Announcement create(String title, String content, String publisherId, 
                               String publisherName, Boolean top, Boolean essential) {
        Announcement announcement = new Announcement();
        announcement.setTitle(title);
        announcement.setContent(content);
        announcement.setPublisherId(publisherId);
        announcement.setPublisherName(publisherName);
        announcement.setTop(top != null ? top : false);
        announcement.setEssential(essential != null ? essential : false);
        return announcementRepository.save(announcement);
    }

    public List<Announcement> getAll() {
        return announcementRepository.findAllByOrderByTopDescCreatedAtDesc();
    }

    public List<Announcement> getEssential() {
        return announcementRepository.findByEssentialTrue();
    }

    public Announcement getById(Long id) {
        return announcementRepository.findById(id).orElse(null);
    }

    public boolean update(Long id, String title, String content, Boolean top, Boolean essential) {
        Announcement announcement = announcementRepository.findById(id).orElse(null);
        if (announcement != null) {
            announcement.setTitle(title);
            announcement.setContent(content);
            if (top != null) announcement.setTop(top);
            if (essential != null) announcement.setEssential(essential);
            announcementRepository.save(announcement);
            return true;
        }
        return false;
    }

    public boolean delete(Long id) {
        if (announcementRepository.existsById(id)) {
            announcementRepository.deleteById(id);
            return true;
        }
        return false;
    }
}