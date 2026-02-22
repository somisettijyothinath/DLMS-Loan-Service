package com.example.library.loan.service;
import com.example.library.loan.dto.BookResponse;
import com.example.library.loan.dto.UserResponse;
import com.example.library.loan.entity.LoanEntity;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface LoanService {
    Mono<LoanEntity> issueLoan(Long userId, Long bookId, Long copyId);
    Mono<LoanEntity> returnLoan(String loanId);
    Flux<LoanEntity> getStudentLoans(Long userId);
    Flux<LoanEntity> getLibrarianActiveLoans();
    Flux<LoanEntity> getOverdueLoans();
    Mono<Long> getUserActiveLoanCount(Long userId);
    
    Flux<LoanEntity> getAllLoans();
    Mono<UserResponse> getUserDetails(Long userId);
    Mono<BookResponse> getBookDetails(Long bookId, Long copyId);
    
}
