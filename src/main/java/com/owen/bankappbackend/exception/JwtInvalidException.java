package com.owen.bankappbackend.exception;

public class JwtInvalidException extends AuthenticationException {
    public JwtInvalidException(String message) {
        super(message);
    }
}
