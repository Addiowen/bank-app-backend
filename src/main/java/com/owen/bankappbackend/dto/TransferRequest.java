package com.owen.bankappbackend.dto;

import java.math.BigDecimal;

public record TransferRequest(
        String destinationAccount,
        BigDecimal amount
) {}

