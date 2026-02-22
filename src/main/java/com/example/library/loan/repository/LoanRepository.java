package com.example.library.loan.repository;

import com.example.library.loan.entity.LoanEntity;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface LoanRepository extends ReactiveMongoRepository<LoanEntity, String> {
    Flux<LoanEntity> findByUserIdAndStatusOrderByLoanDateDesc(Long userId, String status);
    Flux<LoanEntity> findByStatusOrderByDueDateAsc(String status);
    Flux<LoanEntity> findByStatusAndDueDateBefore(String status, java.time.LocalDateTime date);
    Flux<LoanEntity> findByCopyIdAndStatus(Long copyId, String status);
    Mono<Long> countByUserIdAndStatus(Long userId, String status);
    Flux<LoanEntity> findByCopyId(Long copyId);
}
