package com.example.app.dto.request;

import lombok.Data;

@Data
public class SelectionRequest {
    private String studentId;
    private Long topicId;
    private String remark;
}