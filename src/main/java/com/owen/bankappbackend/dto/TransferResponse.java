package com.owen.bankappbackend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
public class TransferResponse {
    private String sourceAccount;
    private String destinationAccount;
    private BigDecimal balance;
}
