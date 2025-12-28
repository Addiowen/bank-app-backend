package com.owen.bankappbackend.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "customer")
@Data
public class Customer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String customerId;

    private String name;
    private String email;

    private String pin;

    private LocalDateTime createdAt = LocalDateTime.now();

    @OneToOne(mappedBy = "customer", cascade = CascadeType.ALL)
    private Account account;
}

