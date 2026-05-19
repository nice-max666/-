package com.example.app.repository;

import com.example.app.entity.TopicSelection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TopicSelectionRepository extends JpaRepository<TopicSelection, Long> {
    List<TopicSelection> findByStudentId(String studentId);
    List<TopicSelection> findByTopicId(Long topicId);
    List<TopicSelection> findByStatus(String status);
    Optional<TopicSelection> findByStudentIdAndTopicId(String studentId, Long topicId);
    List<TopicSelection> findByTopicIdAndStatus(Long topicId, String status);
}