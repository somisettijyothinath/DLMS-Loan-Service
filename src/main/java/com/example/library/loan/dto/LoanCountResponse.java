package com.example.library.loan.dto;

import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoanCountResponse {
    private Long userId;
    private Long activeLoans;
    private Long totalLoans;
}
