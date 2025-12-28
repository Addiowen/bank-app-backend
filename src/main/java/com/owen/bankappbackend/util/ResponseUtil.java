package com.owen.bankappbackend.util;

import com.owen.bankappbackend.dto.ApiResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class ResponseUtil {

    // Define a readable date-time format
    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public static <T> ResponseEntity<ApiResponse<T>> success(
            HttpStatus status,
            String message,
            T data
    ) {
        return ResponseEntity.status(status)
                .body(ApiResponse.<T>builder()
                        .code(status.value())
                        .message(message)
                        .data(data)
                        .timestamp(LocalDateTime.now().format(FORMATTER))
                        .build());
    }

    public static ResponseEntity<ApiResponse<Void>> error(
            HttpStatus status,
            String message
    ) {
        return ResponseEntity.status(status)
                .body(ApiResponse.<Void>builder()
                        .code(status.value())
                        .message(message)
                        .timestamp(LocalDateTime.now().format(FORMATTER))
                        .build());
    }
}