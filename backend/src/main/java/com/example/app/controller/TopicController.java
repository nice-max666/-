package com.example.app.controller;

import com.example.app.dto.response.ApiResponse;
import com.example.app.entity.Topic;
import com.example.app.service.TopicService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/topics")
public class TopicController {
    
    @Autowired
    private TopicService topicService;

    @GetMapping
    public ApiResponse<List<Topic>> getAllTopics() {
        return ApiResponse.success(topicService.getAllTopics());
    }

    @GetMapping("/{topicId}")
    public ApiResponse<Topic> getTopicById(@PathVariable Long topicId) {
        Topic topic = topicService.getTopicById(topicId);
        if (topic != null) {
            return ApiResponse.success(topic);
        }
        return ApiResponse.error(404, "选题不存在");
    }

    @GetMapping("/teacher/{teacherId}")
    public ApiResponse<List<Topic>> getTopicsByTeacherId(@PathVariable String teacherId) {
        return ApiResponse.success(topicService.getTopicsByTeacherId(teacherId));
    }

    @GetMapping("/status/{status}")
    public ApiResponse<List<Topic>> getTopicsByStatus(@PathVariable String status) {
        return ApiResponse.success(topicService.getTopicsByStatus(status));
    }

    @PostMapping
    public ApiResponse<Topic> createTopic(@RequestBody Topic topic) {
        return ApiResponse.success("创建成功", topicService.createTopic(topic));
    }

    @PutMapping("/{topicId}")
    public ApiResponse<Topic> updateTopic(@PathVariable Long topicId, @RequestBody Topic topic) {
        Topic updated = topicService.updateTopic(topicId, topic);
        if (updated != null) {
            return ApiResponse.success("更新成功", updated);
        }
        return ApiResponse.error(404, "选题不存在");
    }

    @PutMapping("/{topicId}/status")
    public ApiResponse<Topic> updateTopicStatus(@PathVariable Long topicId, @RequestParam String status) {
        Topic updated = topicService.updateTopicStatus(topicId, status);
        if (updated != null) {
            return ApiResponse.success("状态更新成功", updated);
        }
        return ApiResponse.error(404, "选题不存在");
    }

    @DeleteMapping("/{topicId}")
    public ApiResponse<?> deleteTopic(@PathVariable Long topicId) {
        topicService.deleteTopic(topicId);
        return ApiResponse.success("删除成功", null);
    }
}