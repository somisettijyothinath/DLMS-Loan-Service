package com.example.library.loan.entity;

import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "loans")
public class LoanEntity {
    @Id
    private String id;
    
    @Indexed
    private Long userId;        // From USER-SERVICE
    
    @Indexed
    private Long bookId;        // From CATALOG-SERVICE
    
    @Indexed
    private Long copyId;        // From CATALOG-SERVICE
    
    private String status;      // ACTIVE, RETURNED, OVERDUE
    
    private LocalDateTime loanDate;
    private LocalDateTime dueDate;
    private LocalDateTime returnDate;
}
