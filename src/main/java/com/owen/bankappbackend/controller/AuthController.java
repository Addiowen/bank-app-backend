package com.owen.bankappbackend.controller;

import com.owen.bankappbackend.dto.*;
import com.owen.bankappbackend.service.AuthService;
import com.owen.bankappbackend.service.CustomerService;
import com.owen.bankappbackend.util.ResponseUtil;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final CustomerService customerService;
    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<RegisterResponse>> register(
            @Valid @RequestBody RegisterRequest request) {

        RegisterResponse response = customerService.register(request);

        return ResponseUtil.success(
                HttpStatus.CREATED,
                "Customer registered successfully",
                response
        );
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponse>> login(
            @Valid @RequestBody LoginRequest request) {

        LoginResponse response = authService.login(request);

        return ResponseUtil.success(
                HttpStatus.OK,
                "Login successful",
                response
        );
    }
}
