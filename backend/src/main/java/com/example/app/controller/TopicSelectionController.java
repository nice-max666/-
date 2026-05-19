package com.example.app.controller;

import com.example.app.dto.response.ApiResponse;
import com.example.app.entity.TopicSelection;
import com.example.app.service.TopicSelectionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/selections")
public class TopicSelectionController {
    
    @Autowired
    private TopicSelectionService topicSelectionService;

    @GetMapping
    public ApiResponse<List<TopicSelection>> getAllSelections() {
        return ApiResponse.success(topicSelectionService.getAllSelections());
    }

    @GetMapping("/{selectionId}")
    public ApiResponse<TopicSelection> getSelectionById(@PathVariable Long selectionId) {
        TopicSelection selection = topicSelectionService.getSelectionById(selectionId);
        if (selection != null) {
            return ApiResponse.success(selection);
        }
        return ApiResponse.error(404, "选题记录不存在");
    }

    @GetMapping("/student/{studentId}")
    public ApiResponse<List<TopicSelection>> getSelectionsByStudentId(@PathVariable String studentId) {
        return ApiResponse.success(topicSelectionService.getSelectionsByStudentId(studentId));
    }

    @GetMapping("/topic/{topicId}")
    public ApiResponse<List<TopicSelection>> getSelectionsByTopicId(@PathVariable Long topicId) {
        return ApiResponse.success(topicSelectionService.getSelectionsByTopicId(topicId));
    }

    @PostMapping
    public ApiResponse<TopicSelection> applyTopic(@RequestBody Map<String, Object> request) {
        String studentId = (String) request.get("studentId");
        Long topicId = ((Number) request.get("topicId")).longValue();
        String remark = (String) request.get("remark");
        
        TopicSelection selection = topicSelectionService.applyTopic(studentId, topicId, remark);
        if (selection != null) {
            return ApiResponse.success("申请成功", selection);
        }
        return ApiResponse.error(400, "申请失败，选题可能已满或不存在");
    }

    @PutMapping("/{selectionId}/accept")
    public ApiResponse<TopicSelection> acceptSelection(@PathVariable Long selectionId) {
        TopicSelection selection = topicSelectionService.acceptSelection(selectionId);
        if (selection != null) {
            return ApiResponse.success("已接受", selection);
        }
        return ApiResponse.error(400, "操作失败");
    }

    @PutMapping("/{selectionId}/reject")
    public ApiResponse<TopicSelection> rejectSelection(@PathVariable Long selectionId) {
        TopicSelection selection = topicSelectionService.rejectSelection(selectionId);
        if (selection != null) {
            return ApiResponse.success("已拒绝", selection);
        }
        return ApiResponse.error(400, "操作失败");
    }

    @DeleteMapping("/{selectionId}")
    public ApiResponse<?> deleteSelection(@PathVariable Long selectionId) {
        topicSelectionService.deleteSelection(selectionId);
        return ApiResponse.success("删除成功", null);
    }
}