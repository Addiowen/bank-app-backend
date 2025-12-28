package com.owen.bankappbackend.exception;

import com.owen.bankappbackend.dto.ApiError;
import com.owen.bankappbackend.dto.ApiResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiResponse<Void>> handleBadRequest(IllegalArgumentException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.<Void>builder()
                        .code(HttpStatus.BAD_REQUEST.value())
                        .message("Bad request")
                        .error(ApiError.builder()
                                .errorCode("BAD_REQUEST")
                                .errorMessage(ex.getMessage())
                                .build())
                        .timestamp(LocalDateTime.now().format(FORMATTER))
                        .build());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiResponse<Void>> handleDataIntegrity(DataIntegrityViolationException ex) {
        log.warn("Data integrity violation", ex);

        String errorMessage = "Duplicate or invalid data";
        String cause = ex.getMostSpecificCause().getMessage();
        if (cause != null) {
            if (cause.contains("CUSTOMER_ID")) {
                errorMessage = "Customer ID already exists";
            } else if (cause.contains("EMAIL")) {
                errorMessage = "Email is already registered";
            }
        }

        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(ApiResponse.<Void>builder()
                        .code(HttpStatus.CONFLICT.value())
                        .message("Request conflict")
                        .error(ApiError.builder()
                                .errorCode("CONFLICT")
                                .errorMessage(errorMessage)
                                .build())
                        .timestamp(LocalDateTime.now().format(FORMATTER))
                        .build());
    }

    @ExceptionHandler(JwtExpiredException.class)
    public ResponseEntity<ApiResponse<Void>> handleJwtExpired(JwtExpiredException ex) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(ApiResponse.<Void>builder()
                        .code(HttpStatus.UNAUTHORIZED.value())
                        .message("Token expired")
                        .error(ApiError.builder()
                                .errorCode("JWT_EXPIRED")
                                .errorMessage(ex.getMessage())
                                .build())
                        .timestamp(LocalDateTime.now().format(FORMATTER))
                        .build());
    }

    @ExceptionHandler(JwtInvalidException.class)
    public ResponseEntity<ApiResponse<Void>> handleJwtInvalid(JwtInvalidException ex) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(ApiResponse.<Void>builder()
                        .code(HttpStatus.UNAUTHORIZED.value())
                        .message("Invalid token")
                        .error(ApiError.builder()
                                .errorCode("JWT_INVALID")
                                .errorMessage(ex.getMessage())
                                .build())
                        .timestamp(LocalDateTime.now().format(FORMATTER))
                        .build());
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ApiResponse<Void>> handleAuthentication(AuthenticationException ex) {
        log.warn("Authentication failed", ex);

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(ApiResponse.<Void>builder()
                        .code(HttpStatus.UNAUTHORIZED.value())
                        .message("Authentication failed")
                        .error(ApiError.builder()
                                .errorCode("AUTH_FAILED")
                                .errorMessage(ex.getMessage())
                                .build())
                        .timestamp(LocalDateTime.now().format(FORMATTER))
                        .build());
    }

    @ExceptionHandler(InsufficientBalanceException.class)
    public ResponseEntity<ApiResponse<Void>> handleInsufficientBalance(InsufficientBalanceException ex) {
        log.warn("Insufficient balance", ex);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.<Void>builder()
                        .code(HttpStatus.BAD_REQUEST.value())
                        .message("Insufficient balance")
                        .error(ApiError.builder()
                                .errorCode("INSUFFICIENT_BALANCE")
                                .errorMessage(ex.getMessage())
                                .build())
                        .timestamp(LocalDateTime.now().format(FORMATTER))
                        .build());
    }

    @ExceptionHandler(AccountNotFoundException.class)
    public ResponseEntity<ApiResponse<Void>> handleAccountNotFound(AccountNotFoundException ex) {
        log.warn("Account not found", ex);
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ApiResponse.<Void>builder()
                        .code(HttpStatus.NOT_FOUND.value())
                        .message("Account not found")
                        .error(ApiError.builder()
                                .errorCode("ACCOUNT_NOT_FOUND")
                                .errorMessage(ex.getMessage())
                                .build())
                        .timestamp(LocalDateTime.now().format(FORMATTER))
                        .build());
    }

    @ExceptionHandler(InvalidTransferException.class)
    public ResponseEntity<ApiResponse<Void>> handleInvalidTransfer(InvalidTransferException ex) {
        log.warn("Invalid transfer", ex);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.<Void>builder()
                        .code(HttpStatus.BAD_REQUEST.value())
                        .message("Invalid transfer")
                        .error(ApiError.builder()
                                .errorCode("INVALID_TRANSFER")
                                .errorMessage(ex.getMessage())
                                .build())
                        .timestamp(LocalDateTime.now().format(FORMATTER))
                        .build());
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ApiResponse<Void>> handleRuntime(RuntimeException ex) {
        log.error("Unhandled exception", ex);

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.<Void>builder()
                        .code(HttpStatus.INTERNAL_SERVER_ERROR.value())
                        .message("Internal server error")
                        .error(ApiError.builder()
                                .errorCode("INTERNAL_ERROR")
                                .errorMessage("Something went wrong")
                                .build())
                        .timestamp(LocalDateTime.now().format(FORMATTER))
                        .build());
    }
}
