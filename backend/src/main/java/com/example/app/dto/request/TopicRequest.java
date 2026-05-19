package com.example.app.dto.request;

import lombok.Data;

@Data
public class TopicRequest {
    private String title;
    private String description;
    private String requirements;
    private String teacherId;
    private Integer maxStudents;
    private String category;
}