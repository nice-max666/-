package com.example.app.controller;

import com.example.app.dto.response.ApiResponse;
import com.example.app.service.TopicSimilarityService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/topics/similarity")
@CrossOrigin(origins = "*")
public class TopicSimilarityController {

    @Autowired
    private TopicSimilarityService similarityService;

    @PostMapping("/check")
    public ApiResponse<Map<String, Object>> checkSimilarity(@RequestBody Map<String, String> request) {
        String title = request.get("title");
        String description = request.get("description");
        String requirements = request.get("requirements");

        Map<String, Object> result = similarityService.checkSimilarity(title, description, requirements);
        return ApiResponse.success(result);
    }

    @GetMapping("/find/{topicId}")
    public ApiResponse<?> findSimilarTopics(
            @PathVariable Long topicId,
            @RequestParam(defaultValue = "0.5") double threshold) {
        return ApiResponse.success(similarityService.findSimilarTopics(topicId, threshold));
    }
}