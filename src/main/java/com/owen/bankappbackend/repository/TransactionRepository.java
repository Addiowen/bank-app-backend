package com.owen.bankappbackend.repository;

import com.owen.bankappbackend.model.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    Optional<Transaction> findByTransactionId(String transactionId);
    List<Transaction> findTop10BySourceAccountOrDestinationAccountOrderByCreatedAtDesc(
            String sourceAccount,
            String destinationAccount
    );
}

