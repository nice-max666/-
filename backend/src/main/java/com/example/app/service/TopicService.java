package com.example.app.service;

import com.example.app.entity.Topic;

import java.util.List;

public interface TopicService {
    Topic createTopic(Topic topic);
    Topic getTopicById(Long topicId);
    List<Topic> getAllTopics();
    List<Topic> getTopicsByTeacherId(String teacherId);
    List<Topic> getTopicsByStatus(String status);
    Topic updateTopic(Long topicId, Topic topic);
    void deleteTopic(Long topicId);
    Topic updateTopicStatus(Long topicId, String status);
}