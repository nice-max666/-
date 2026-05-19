package com.example.app.entity;

import javax.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Table(name = "topic_selections")
@Data
public class TopicSelection {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "selection_id")
    private Long selectionId;

    @Column(name = "student_id", length = 50)
    private String studentId;

    @Column(name = "topic_id")
    private Long topicId;

    @Column(name = "status", nullable = false, length = 20)
    private String status;

    @Column(name = "apply_time")
    private LocalDateTime applyTime;

    @Column(name = "accept_time")
    private LocalDateTime acceptTime;

    @Column(name = "remark", length = 500)
    private String remark;
}