package com.example.library.loan.service.impl;

import java.time.LocalDateTime;

import org.springframework.core.codec.DecodingException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.server.ResponseStatusException;

import com.example.library.loan.dto.BookCopyResponse;
import com.example.library.loan.dto.BookResponse;
import com.example.library.loan.dto.UserResponse;
import com.example.library.loan.entity.LoanEntity;
import com.example.library.loan.repository.LoanRepository;
import com.example.library.loan.service.LoanService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
@Slf4j
public class LoanServiceImpl implements LoanService {
    
    private final LoanRepository loanRepository;
    private final WebClient catalogWebClient;
    private final WebClient userWebClient;
    
    @Override
    public Mono<LoanEntity> issueLoan(Long userId, Long bookId, Long copyId) {
        log.info("Issue loan: userId={}, bookId={}, copyId={}", userId, bookId, copyId);

        return Mono.zip(
                validateUser(userId),
                validateCopyAvailable(copyId),
                getUserActiveLoanCount(userId)
        )
        .filter(tuple -> {
            boolean available = tuple.getT2().isAvailable();
            boolean underLimit = tuple.getT3() < 5;
            log.info("Loan check → available={}, activeLoans={}", available, tuple.getT3());
            return available && underLimit;
        })
        .switchIfEmpty(Mono.error(
            new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Copy unavailable or loan limit exceeded"
            )
        ))
        .flatMap(tuple -> createAndUpdateLoan(userId, bookId, copyId))
        .doOnSuccess(l -> log.info("✅ Loan issued successfully: {}", l.getId()));
    }

    
    @Override
    public Mono<LoanEntity> returnLoan(String loanId) {
        return loanRepository.findById(loanId)
                .filter(loan -> "ACTIVE".equals(loan.getStatus()))
                .switchIfEmpty(Mono.error(
                    new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Loan not active or not found"
                    )
                ))
                .map(loan -> {
                    loan.setReturnDate(LocalDateTime.now());
                    loan.setStatus("RETURNED");
                    return loan;
                })
                .flatMap(loanRepository::save)
                .flatMap(saved ->
                    updateCatalogCopyStatus(saved.getCopyId(), true)
                        .thenReturn(saved)
                )
                .doOnSuccess(l -> log.info("✅ Loan returned: {}", loanId));
    }

    
    @Override
    public Flux<LoanEntity> getStudentLoans(Long userId) {
        return loanRepository.findByUserIdAndStatusOrderByLoanDateDesc(userId, "ACTIVE");
    }
    
    @Override
    public Flux<LoanEntity> getLibrarianActiveLoans() {
        return loanRepository.findByStatusOrderByDueDateAsc("ACTIVE");
    }
    
    @Override
    public Flux<LoanEntity> getOverdueLoans() {
        return loanRepository.findByStatusAndDueDateBefore("ACTIVE", LocalDateTime.now());
    }
    
    @Override
    public Mono<Long> getUserActiveLoanCount(Long userId) {
        return loanRepository.countByUserIdAndStatus(userId, "ACTIVE");
    }
    
    // VALIDATIONS
    private Mono<UserResponse> validateUser(Long userId) {
        return userWebClient.get().uri("/{id}", userId)
                .retrieve().bodyToMono(UserResponse.class)
                .doOnNext(user -> log.info("✅ User OK: {}", user.getName()));
    }
    
    private Mono<BookCopyResponse> validateCopyAvailable(Long copyId) {
        return catalogWebClient.get().uri("/copies/{id}", copyId)
                .retrieve().bodyToMono(BookCopyResponse.class)
                .doOnNext(copy -> log.info("✅ Copy {} available: {}", copyId, copy.isAvailable()));
    }
    
    private Mono<LoanEntity> createAndUpdateLoan(Long userId, Long bookId, Long copyId) {
        LoanEntity loan = LoanEntity.builder()
                .userId(userId)
                .bookId(bookId)
                .copyId(copyId)
                .status("ACTIVE")
                .loanDate(LocalDateTime.now())
                .dueDate(LocalDateTime.now().plusDays(14))
                .build();

        return loanRepository.save(loan)
                .flatMap(saved ->
                    updateCatalogCopyStatus(copyId, false)
                        .thenReturn(saved)
                );
    }

    
    private Mono<Void> updateCatalogCopyStatus(Long copyId, boolean available) {
        String status = available ? "AVAILABLE" : "LOANED_OUT";

        return catalogWebClient.patch()
                .uri(uriBuilder -> uriBuilder
                        .path("/copies/{id}/status")
                        .queryParam("status", status)
                        .build(copyId))
                .retrieve()
                .bodyToMono(Void.class);
    }
    
 // helper that tolerantly reads either an object or an array response for a copy
    private Mono<BookCopyResponse> fetchCopy(Long copyId) {
        return catalogWebClient.get()
                .uri("/copies/{id}", copyId)
                .retrieve()
                .bodyToMono(BookCopyResponse.class)
                .onErrorResume(DecodingException.class, ex ->
                    // fallback: catalog returned an array - try to read array and take first element
                    catalogWebClient.get()
                        .uri("/copies/{id}", copyId)
                        .retrieve()
                        .bodyToMono(BookCopyResponse[].class)
                        .flatMap(arr -> {
                            if (arr != null && arr.length > 0) {
                                return Mono.just(arr[0]);
                            } else {
                                return Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND, "Copy not found"));
                            }
                        })
                )
                .flatMap(copy -> copy != null
                        ? Mono.just(copy)
                        : Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND, "Copy not found")));
    }

    /*
     * Business logic methods exposed for controller enrichment:
     * - getUserDetails: fetches user info from user service.
     * - getBookDetails: fetches book metadata and copy info from catalog and merges into BookResponse.
     */
    @Override
    public Mono<UserResponse> getUserDetails(Long userId) {
        return userWebClient.get()
                .uri("/{id}", userId)
                .retrieve()
                .bodyToMono(UserResponse.class)
                .doOnNext(user -> log.info("Fetched user details for id={}: {}", userId, user.getName()));
    }

    @Override
    public Flux<LoanEntity> getAllLoans() {
        return loanRepository.findAll()
                .sort((a, b) -> b.getLoanDate().compareTo(a.getLoanDate()));
    }

    @Override
    public Mono<BookResponse> getBookDetails(Long bookId, Long copyId) {
        Mono<BookResponse> bookMono = catalogWebClient.get()
                .uri("/{id}", bookId)
                .retrieve()
                .bodyToMono(BookResponse.class);

        Mono<BookCopyResponse> copyMono = fetchCopy(copyId);

        return Mono.zip(bookMono, copyMono)
                .map(tuple -> {
                    BookResponse book = tuple.getT1();
                    BookCopyResponse copy = tuple.getT2();

                    // enrich book response with copy-specific details
                    book.setCopyId(copy.getId());
                    // adapt to the copy DTO field available in your project
                    book.setLocation(copy.getRackLocation());
                    return book;
                })
                .doOnNext(b -> log.info("Fetched book+copy details for bookId={}, copyId={}", bookId, copyId));
    }

}
