package com.example.app.controller;

import com.example.app.dto.response.ApiResponse;
import com.example.app.entity.OperationLog;
import com.example.app.service.OperationLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/logs")
@CrossOrigin(origins = "*")
public class OperationLogController {

    @Autowired
    private OperationLogService logService;

    @GetMapping
    public ApiResponse<Page<OperationLog>> getLogs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.success(logService.getLogs(page, size));
    }

    @GetMapping("/user/{userId}")
    public ApiResponse<List<OperationLog>> getByUserId(@PathVariable String userId) {
        return ApiResponse.success(logService.getByUserId(userId));
    }

    @GetMapping("/module/{module}")
    public ApiResponse<List<OperationLog>> getByModule(@PathVariable String module) {
        return ApiResponse.success(logService.getByModule(module));
    }

    @GetMapping("/search")
    public ApiResponse<Page<OperationLog>> searchLogs(
            @RequestParam(required = false) String userId,
            @RequestParam(required = false) String module,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.success(logService.searchLogs(userId, module, startTime, endTime, page, size));
    }

    @GetMapping("/statistics")
    public ApiResponse<List<Object[]>> getStatistics() {
        return ApiResponse.success(logService.getModuleStatistics());
    }
}