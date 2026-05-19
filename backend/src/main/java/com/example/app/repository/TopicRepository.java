package com.example.app.repository;

import com.example.app.entity.Topic;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TopicRepository extends JpaRepository<Topic, Long> {
    List<Topic> findByTeacherId(String teacherId);
    List<Topic> findByStatus(String status);
    List<Topic> findByCategory(String category);
    List<Topic> findByStatusAndTeacherId(String status, String teacherId);
}