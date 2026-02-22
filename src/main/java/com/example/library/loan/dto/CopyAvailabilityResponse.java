package com.example.library.loan.dto;

import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CopyAvailabilityResponse {
    private Long copyId;
    private boolean available;
    private String status;
}
