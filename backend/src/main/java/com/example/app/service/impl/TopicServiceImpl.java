package com.example.app.service.impl;

import com.example.app.entity.Topic;
import com.example.app.repository.TopicRepository;
import com.example.app.service.TopicService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TopicServiceImpl implements TopicService {
    
    @Autowired
    private TopicRepository topicRepository;

    @Override
    public Topic createTopic(Topic topic) {
        topic.setCurrentStudents(0);
        topic.setStatus("active");
        return topicRepository.save(topic);
    }

    @Override
    public Topic getTopicById(Long topicId) {
        return topicRepository.findById(topicId).orElse(null);
    }

    @Override
    public List<Topic> getAllTopics() {
        return topicRepository.findAll();
    }

    @Override
    public List<Topic> getTopicsByTeacherId(String teacherId) {
        return topicRepository.findByTeacherId(teacherId);
    }

    @Override
    public List<Topic> getTopicsByStatus(String status) {
        return topicRepository.findByStatus(status);
    }

    @Override
    public Topic updateTopic(Long topicId, Topic topic) {
        Topic existingTopic = topicRepository.findById(topicId).orElse(null);
        if (existingTopic != null) {
            existingTopic.setTitle(topic.getTitle());
            existingTopic.setDescription(topic.getDescription());
            existingTopic.setRequirements(topic.getRequirements());
            existingTopic.setMaxStudents(topic.getMaxStudents());
            existingTopic.setCategory(topic.getCategory());
            return topicRepository.save(existingTopic);
        }
        return null;
    }

    @Override
    public void deleteTopic(Long topicId) {
        topicRepository.deleteById(topicId);
    }

    @Override
    public Topic updateTopicStatus(Long topicId, String status) {
        Topic topic = topicRepository.findById(topicId).orElse(null);
        if (topic != null) {
            topic.setStatus(status);
            return topicRepository.save(topic);
        }
        return null;
    }
}