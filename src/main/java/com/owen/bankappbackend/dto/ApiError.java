package com.owen.bankappbackend.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ApiError {
    private String errorCode;
    private String errorMessage;
}

