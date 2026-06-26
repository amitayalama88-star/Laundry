package com.laundro.payments.repository;

import com.laundro.payments.domain.Transaction;
import com.laundro.payments.domain.TransactionType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TransactionRepository extends JpaRepository<Transaction, UUID> {
    Optional<Transaction> findByIdempotencyKey(String idempotencyKey);

    Optional<Transaction> findFirstByOrderIdAndTypeOrderByCreatedAtAsc(UUID orderId, TransactionType type);

    List<Transaction> findByOrderIdOrderByCreatedAtAsc(UUID orderId);
}
