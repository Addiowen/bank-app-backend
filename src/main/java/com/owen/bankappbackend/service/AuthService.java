package com.owen.bankappbackend.service;

import com.owen.bankappbackend.dto.LoginResponse;
import com.owen.bankappbackend.exception.AuthenticationException;
import com.owen.bankappbackend.util.JwtUtil;
import com.owen.bankappbackend.dto.LoginRequest;
import com.owen.bankappbackend.model.Customer;
import com.owen.bankappbackend.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final CustomerRepository customerRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public LoginResponse login(LoginRequest request) {
        Customer customer = customerRepository.findByCustomerId(request.customerId())
                .orElseThrow(() -> new AuthenticationException("Invalid customer ID or PIN"));

        if (!passwordEncoder.matches(request.pin(), customer.getPin())) {
            throw new AuthenticationException("Invalid customer ID or PIN");
        }

        String token = jwtUtil.generateToken(customer.getCustomerId());

        return LoginResponse.builder()
                .customerId(customer.getCustomerId())
                .token(token)
                .build();
    }
}
