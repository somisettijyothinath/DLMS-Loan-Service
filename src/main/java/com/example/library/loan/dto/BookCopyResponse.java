// com.example.library.loan.dto.external.BookCopyResponse.java
package com.example.library.loan.dto;

import lombok.Data;

@Data
public class BookCopyResponse {
	private Long id;
    private Long copyId;
    private Long bookId;
    private String copyNumber;
    private String status;  // AVAILABLE, ISSUED
    private String rackLocation;
    
    
    public boolean isAvailable() {
        return "AVAILABLE".equalsIgnoreCase(status);
    }
}
