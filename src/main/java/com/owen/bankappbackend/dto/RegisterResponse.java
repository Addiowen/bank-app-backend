package com.owen.bankappbackend.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class RegisterResponse {
    private String customerId;
    private String pin;
}
