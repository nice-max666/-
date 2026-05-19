package com.example.app.dto.request;

import lombok.Data;

@Data
public class LoginRequest {
    private String userId;
    private String password;
    private String userType; // student, teacher, admin
}