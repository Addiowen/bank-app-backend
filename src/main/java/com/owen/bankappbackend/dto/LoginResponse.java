package com.owen.bankappbackend.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class LoginResponse {
    private String customerId;
    private String token;
}
