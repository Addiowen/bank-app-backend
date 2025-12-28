package com.owen.bankappbackend.model;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Data
@Table(
        name = "transaction",
        indexes = {
                @Index(name = "idx_tx_source", columnList = "sourceAccount"),
                @Index(name = "idx_tx_destination", columnList = "destinationAccount"),
                @Index(name = "idx_tx_created_at", columnList = "createdAt")
        }
)
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String transactionId;

    private String type;

    private BigDecimal amount;

    private String sourceAccount;

    private String destinationAccount;

    private BigDecimal balanceAfter;

    @CreationTimestamp
    private LocalDateTime createdAt;
}


