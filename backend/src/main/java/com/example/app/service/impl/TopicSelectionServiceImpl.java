package com.example.app.service.impl;

import com.example.app.entity.Topic;
import com.example.app.entity.TopicSelection;
import com.example.app.repository.TopicRepository;
import com.example.app.repository.TopicSelectionRepository;
import com.example.app.service.TopicSelectionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class TopicSelectionServiceImpl implements TopicSelectionService {
    
    @Autowired
    private TopicSelectionRepository topicSelectionRepository;
    
    @Autowired
    private TopicRepository topicRepository;

    @Override
    public TopicSelection applyTopic(String studentId, Long topicId, String remark) {
        Topic topic = topicRepository.findById(topicId).orElse(null);
        if (topic == null || !"active".equals(topic.getStatus())) {
            return null;
        }
        
        if (topic.getCurrentStudents() >= topic.getMaxStudents()) {
            return null;
        }
        
        TopicSelection selection = new TopicSelection();
        selection.setStudentId(studentId);
        selection.setTopicId(topicId);
        selection.setStatus("pending");
        selection.setApplyTime(LocalDateTime.now());
        selection.setRemark(remark);
        
        TopicSelection saved = topicSelectionRepository.save(selection);
        
        topic.setCurrentStudents(topic.getCurrentStudents() + 1);
        topicRepository.save(topic);
        
        return saved;
    }

    @Override
    public TopicSelection getSelectionById(Long selectionId) {
        return topicSelectionRepository.findById(selectionId).orElse(null);
    }

    @Override
    public List<TopicSelection> getAllSelections() {
        return topicSelectionRepository.findAll();
    }

    @Override
    public List<TopicSelection> getSelectionsByStudentId(String studentId) {
        return topicSelectionRepository.findByStudentId(studentId);
    }

    @Override
    public List<TopicSelection> getSelectionsByTopicId(Long topicId) {
        return topicSelectionRepository.findByTopicId(topicId);
    }

    @Override
    public TopicSelection acceptSelection(Long selectionId) {
        TopicSelection selection = topicSelectionRepository.findById(selectionId).orElse(null);
        if (selection != null && "pending".equals(selection.getStatus())) {
            selection.setStatus("accepted");
            selection.setAcceptTime(LocalDateTime.now());
            return topicSelectionRepository.save(selection);
        }
        return null;
    }

    @Override
    public TopicSelection rejectSelection(Long selectionId) {
        TopicSelection selection = topicSelectionRepository.findById(selectionId).orElse(null);
        if (selection != null && "pending".equals(selection.getStatus())) {
            selection.setStatus("rejected");
            return topicSelectionRepository.save(selection);
        }
        return null;
    }

    @Override
    public void deleteSelection(Long selectionId) {
        topicSelectionRepository.deleteById(selectionId);
    }
}