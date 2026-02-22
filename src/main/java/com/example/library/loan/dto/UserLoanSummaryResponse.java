package com.example.library.loan.dto;

import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserLoanSummaryResponse {
    private String id;
    private Long userId;
    private Long bookId;
    private Long copyId;
    private String status;
    private LocalDateTime dueDate;
}
