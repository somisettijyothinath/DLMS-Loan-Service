package com.example.library.loan.dto;

import lombok.Data;

@Data
public class UserResponse {
    private Long userId;
    private String id; 
    private String name;
    private String role;
    private String email;
    private String phoneNumber;
    private String studentId;
}
