package com.example.app.entity;

import javax.persistence.*;
import lombok.Data;

@Entity
@Table(name = "teachers")
@Data
public class Teacher {
    @Id
    @Column(name = "teacher_id", length = 50)
    private String teacherId;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "password", nullable = false, length = 255)
    private String password;

    @Column(name = "title", length = 50)
    private String title;

    @Column(name = "department", length = 100)
    private String department;

    @Column(name = "email", length = 100)
    private String email;

    @Column(name = "phone", length = 20)
    private String phone;
}