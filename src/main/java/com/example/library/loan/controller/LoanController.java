package com.example.library.loan.controller;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import com.example.library.loan.dto.BookResponse;
import com.example.library.loan.dto.IssueLoanRequest;
import com.example.library.loan.dto.LoanResponse;
import com.example.library.loan.dto.UserResponse;
import com.example.library.loan.entity.LoanEntity;
import com.example.library.loan.service.LoanService;

import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@CrossOrigin(
	    origins = "*",
	    allowedHeaders = "*",
	    methods = {RequestMethod.GET, RequestMethod.POST, RequestMethod.PUT, RequestMethod.DELETE, RequestMethod.OPTIONS}
	)
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class LoanController {
    
    private final LoanService loanService;
    
    // Student Dashboard
    @GetMapping("/student/{userId}/loans")
    public Flux<LoanResponse> getStudentLoans(@PathVariable Long userId) {
        return loanService.getStudentLoans(userId)
                .map(this::toResponse);
    }
    
    // Librarian Dashboard  
    @GetMapping("/librarian/loans/active")
    public Flux<LoanResponse> getActiveLoans() {
        return loanService.getLibrarianActiveLoans()
                .map(this::toResponse);
    }
    
    @GetMapping("/librarian/loans/overdue")
    public Flux<LoanResponse> getOverdueLoans() {
        return loanService.getOverdueLoans()
                .map(this::toResponse);
    }
    
    // Issue Loan
    @PostMapping("/loans/issue")
    public Mono<LoanResponse> issueLoan(@RequestBody IssueLoanRequest request) {
        return loanService.issueLoan(request.getUserId(), request.getBookId(), request.getCopyId())
                .map(this::toResponse);
    }
    
    // Return Loan
    @PutMapping("/loans/return/{loanId}")
    public Mono<LoanResponse> returnLoan(@PathVariable String loanId) {
        return loanService.returnLoan(loanId)
                .map(this::toResponse);
    }
    
    @GetMapping("/getAllLoans")
    public Flux<LoanResponse> getAllLoans() {
        return loanService.getAllLoans()
                .flatMap(this::toResponseWithDetails);
    }
    
    private LoanResponse toResponse(LoanEntity loan) {
        return LoanResponse.builder()
                .id(loan.getId())
                .userId(loan.getUserId())
                .bookId(loan.getBookId())
                .copyId(loan.getCopyId())
                .status(loan.getStatus())
                .loanDate(loan.getLoanDate())
                .dueDate(loan.getDueDate())
                .returnDate(loan.getReturnDate())
                .build();
    }
    
    private Mono<LoanResponse> toResponseWithDetails(LoanEntity loan) {
        Mono<UserResponse> userMono = loanService.getUserDetails(loan.getUserId());
        Mono<BookResponse> bookMono = loanService.getBookDetails(loan.getBookId(), loan.getCopyId());

        return Mono.zip(userMono, bookMono)
                .map(tuple -> {
                    UserResponse user = tuple.getT1();
                    BookResponse book = tuple.getT2();

                    return LoanResponse.builder()
                            .id(loan.getId())
                            .userId(loan.getUserId())
                            .user(user)
                            .bookId(loan.getBookId())
                            .copyId(loan.getCopyId())
                            .book(book)
                            .status(loan.getStatus())
                            .loanDate(loan.getLoanDate())
                            .dueDate(loan.getDueDate())
                            .returnDate(loan.getReturnDate())
                            .build();
                });
    }
    
    
}
