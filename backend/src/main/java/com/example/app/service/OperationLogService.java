package com.example.app.service;

import com.example.app.entity.OperationLog;
import com.example.app.repository.OperationLogRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class OperationLogService {

    @Autowired
    private OperationLogRepository logRepository;

    public OperationLog saveLog(OperationLog log) {
        return logRepository.save(log);
    }

    public Page<OperationLog> getLogs(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        return logRepository.findAll(pageable);
    }

    public List<OperationLog> getByUserId(String userId) {
        return logRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    public List<OperationLog> getByModule(String module) {
        return logRepository.findByModuleOrderByCreatedAtDesc(module);
    }

    public List<OperationLog> searchLogs(String userId, String module, LocalDateTime startTime, LocalDateTime endTime) {
        return logRepository.searchLogs(userId, module, startTime, endTime);
    }

    public List<Object[]> getModuleStatistics() {
        return logRepository.getModuleStatistics();
    }

    public Page<OperationLog> searchLogs(String userId, String module, LocalDateTime startTime,
                                         LocalDateTime endTime, int page, int size) {
        Sort sort = Sort.by("createdAt").descending();
        Pageable pageable = PageRequest.of(page, size, sort);

        List<OperationLog> logs = logRepository.searchLogs(userId, module, startTime, endTime);
        int start = (int) pageable.getOffset();
        int end = Math.min((start + pageable.getPageSize()), logs.size());

        return new org.springframework.data.domain.PageImpl<>(
                logs.subList(start, end), pageable, logs.size());
    }
}