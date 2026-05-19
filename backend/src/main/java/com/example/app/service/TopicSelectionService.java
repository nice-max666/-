package com.example.app.service;

import com.example.app.entity.TopicSelection;

import java.util.List;

public interface TopicSelectionService {
    TopicSelection applyTopic(String studentId, Long topicId, String remark);
    TopicSelection getSelectionById(Long selectionId);
    List<TopicSelection> getAllSelections();
    List<TopicSelection> getSelectionsByStudentId(String studentId);
    List<TopicSelection> getSelectionsByTopicId(Long topicId);
    TopicSelection acceptSelection(Long selectionId);
    TopicSelection rejectSelection(Long selectionId);
    void deleteSelection(Long selectionId);
}