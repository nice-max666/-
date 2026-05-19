package com.example.app.controller;

import com.example.app.dto.response.ApiResponse;
import com.example.app.service.StatisticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/statistics")
@CrossOrigin(origins = "*")
public class StatisticsController {

    @Autowired
    private StatisticsService statisticsService;

    @GetMapping("/dashboard")
    public ApiResponse<Map<String, Object>> getDashboard() {
        return ApiResponse.success(statisticsService.getDashboardStatistics());
    }

    @GetMapping("/categories")
    public ApiResponse<List<Map<String, Object>>> getCategoryStatistics() {
        return ApiResponse.success(statisticsService.getTopicCategoryStatistics());
    }

    @GetMapping("/teachers/workload")
    public ApiResponse<List<Map<String, Object>>> getTeacherWorkload() {
        return ApiResponse.success(statisticsService.getTeacherWorkloadStatistics());
    }

    @GetMapping("/trend/monthly")
    public ApiResponse<List<Map<String, Object>>> getMonthlyTrend() {
        return ApiResponse.success(statisticsService.getMonthlySelectionTrend());
    }

    @GetMapping("/selection/status")
    public ApiResponse<Map<String, Object>> getSelectionStatus() {
        return ApiResponse.success(statisticsService.getSelectionStatusDistribution());
    }
}