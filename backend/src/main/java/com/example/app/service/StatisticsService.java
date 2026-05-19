package com.example.app.service;

import com.example.app.entity.Student;
import com.example.app.entity.Teacher;
import com.example.app.entity.Topic;
import com.example.app.entity.TopicSelection;
import com.example.app.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class StatisticsService {

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private TeacherRepository teacherRepository;

    @Autowired
    private TopicRepository topicRepository;

    @Autowired
    private TopicSelectionRepository selectionRepository;

    public Map<String, Object> getDashboardStatistics() {
        Map<String, Object> stats = new HashMap<>();

        long totalStudents = studentRepository.count();
        long totalTeachers = teacherRepository.count();
        long totalTopics = topicRepository.count();
        long totalSelections = selectionRepository.count();

        long approvedSelections = selectionRepository.findAll().stream()
                .filter(s -> "accepted".equals(s.getStatus()))
                .count();

        long pendingSelections = selectionRepository.findAll().stream()
                .filter(s -> "pending".equals(s.getStatus()))
                .count();

        long activeTopics = topicRepository.findAll().stream()
                .filter(t -> "active".equals(t.getStatus()))
                .count();

        stats.put("totalStudents", totalStudents);
        stats.put("totalTeachers", totalTeachers);
        stats.put("totalTopics", totalTopics);
        stats.put("totalSelections", totalSelections);
        stats.put("approvedSelections", approvedSelections);
        stats.put("pendingSelections", pendingSelections);
        stats.put("activeTopics", activeTopics);
        stats.put("approvalRate", totalSelections > 0 ?
                Math.round((double) approvedSelections / totalSelections * 100) : 0);

        return stats;
    }

    public List<Map<String, Object>> getTopicCategoryStatistics() {
        List<Topic> topics = topicRepository.findAll();
        Map<String, Integer> categoryCount = new HashMap<>();

        for (Topic topic : topics) {
            String category = topic.getCategory() != null ? topic.getCategory() : "未分类";
            categoryCount.put(category, categoryCount.getOrDefault(category, 0) + 1);
        }

        List<Map<String, Object>> result = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : categoryCount.entrySet()) {
            Map<String, Object> item = new HashMap<>();
            item.put("category", entry.getKey());
            item.put("count", entry.getValue());
            result.add(item);
        }

        result.sort((a, b) -> Integer.compare((Integer) b.get("count"), (Integer) a.get("count")));

        return result;
    }

    public List<Map<String, Object>> getTeacherWorkloadStatistics() {
        List<Teacher> teachers = teacherRepository.findAll();
        List<Topic> topics = topicRepository.findAll();
        List<TopicSelection> selections = selectionRepository.findAll();

        Map<String, Integer> topicCount = new HashMap<>();
        Map<String, Integer> studentCount = new HashMap<>();

        for (Topic topic : topics) {
            String teacherId = topic.getTeacherId();
            topicCount.put(teacherId, topicCount.getOrDefault(teacherId, 0) + 1);
        }

        for (TopicSelection selection : selections) {
            if ("accepted".equals(selection.getStatus())) {
                String teacherId = selection.getTopicId() != null ?
                        topics.stream()
                                .filter(t -> t.getTopicId().equals(selection.getTopicId()))
                                .findFirst()
                                .map(t -> t.getTeacherId())
                                .orElse("unknown") : "unknown";
                studentCount.put(teacherId, studentCount.getOrDefault(teacherId, 0) + 1);
            }
        }

        List<Map<String, Object>> result = new ArrayList<>();
        for (Teacher teacher : teachers) {
            Map<String, Object> item = new HashMap<>();
            item.put("teacherId", teacher.getTeacherId());
            item.put("teacherName", teacher.getName());
            item.put("topicCount", topicCount.getOrDefault(teacher.getTeacherId(), 0));
            item.put("studentCount", studentCount.getOrDefault(teacher.getTeacherId(), 0));
            result.add(item);
        }

        result.sort((a, b) -> Integer.compare((Integer) b.get("topicCount"), (Integer) a.get("topicCount")));

        return result;
    }

    public List<Map<String, Object>> getMonthlySelectionTrend() {
        List<TopicSelection> selections = selectionRepository.findAll();

        Map<String, Map<String, Integer>> monthlyData = new TreeMap<>();

        for (TopicSelection selection : selections) {
            if (selection.getApplyTime() != null) {
                String month = String.format("%d-%02d",
                        selection.getApplyTime().getYear(),
                        selection.getApplyTime().getMonthValue());

                monthlyData.putIfAbsent(month, new HashMap<>());
                Map<String, Integer> monthStats = monthlyData.get(month);

                monthStats.put("total", monthStats.getOrDefault("total", 0) + 1);

                String status = selection.getStatus();
                if ("accepted".equals(status)) {
                    monthStats.put("accepted", monthStats.getOrDefault("accepted", 0) + 1);
                } else if ("pending".equals(status)) {
                    monthStats.put("pending", monthStats.getOrDefault("pending", 0) + 1);
                } else if ("rejected".equals(status)) {
                    monthStats.put("rejected", monthStats.getOrDefault("rejected", 0) + 1);
                }
            }
        }

        List<Map<String, Object>> result = new ArrayList<>();
        for (Map.Entry<String, Map<String, Integer>> entry : monthlyData.entrySet()) {
            Map<String, Object> item = new HashMap<>();
            item.put("month", entry.getKey());
            item.putAll(entry.getValue());
            result.add(item);
        }

        return result;
    }

    public Map<String, Object> getSelectionStatusDistribution() {
        List<TopicSelection> selections = selectionRepository.findAll();

        Map<String, Integer> statusCount = new HashMap<>();
        for (TopicSelection selection : selections) {
            String status = selection.getStatus();
            statusCount.put(status, statusCount.getOrDefault(status, 0) + 1);
        }

        List<Map<String, Object>> distribution = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : statusCount.entrySet()) {
            Map<String, Object> item = new HashMap<>();
            item.put("status", entry.getKey());
            item.put("count", entry.getValue());
            item.put("percentage", selections.size() > 0 ?
                    Math.round((double) entry.getValue() / selections.size() * 100) : 0);
            distribution.add(item);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("total", selections.size());
        result.put("distribution", distribution);

        return result;
    }
}