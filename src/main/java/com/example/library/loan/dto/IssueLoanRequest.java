package com.example.library.loan.dto;
import lombok.Data;
@Data
public class IssueLoanRequest {
    private Long userId;
    private Long bookId;
    private Long copyId;
}