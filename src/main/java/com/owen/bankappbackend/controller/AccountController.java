package com.owen.bankappbackend.controller;

import com.owen.bankappbackend.dto.*;
import com.owen.bankappbackend.model.Transaction;
import com.owen.bankappbackend.service.AccountService;
import com.owen.bankappbackend.util.ResponseUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/account")
@RequiredArgsConstructor
@Slf4j
public class AccountController {

    private final AccountService accountService;

    @GetMapping("/balance")
    public ResponseEntity<ApiResponse<BalanceResponse>> getBalance(
            @AuthenticationPrincipal String customerId) {

        BigDecimal balance = accountService.getBalance(customerId);
        return ResponseUtil.success(
                HttpStatus.OK,
                "Balance retrieved successfully",
                new BalanceResponse(balance)
        );
    }

    @PostMapping("/deposit")
    public ResponseEntity<ApiResponse<BalanceResponse>> deposit(
            @AuthenticationPrincipal String customerId,
            @RequestBody AmountRequest request) {

        BigDecimal balance = accountService.deposit(customerId, request.amount());
        return ResponseUtil.success(
                HttpStatus.OK,
                "Deposit successful",
                new BalanceResponse(balance)
        );
    }

    @PostMapping("/withdraw")
    public ResponseEntity<ApiResponse<BalanceResponse>> withdraw(
            @AuthenticationPrincipal String customerId,
            @RequestBody AmountRequest request) {

        BigDecimal balance = accountService.withdraw(customerId, request.amount());
        return ResponseUtil.success(
                HttpStatus.OK,
                "Withdrawal successful",
                new BalanceResponse(balance)
        );
    }

    @PostMapping("/transfer")
    public ResponseEntity<ApiResponse<TransferResponse>> transfer(
            @AuthenticationPrincipal String customerId,
            @RequestBody TransferRequest request) {

        BigDecimal balance = accountService.transfer(
                customerId,
                request.destinationAccount(),
                request.amount()
        );

        String sourceAccount = accountService.getAccountNumber(customerId);
        String destinationAccount = request.destinationAccount();

        return ResponseUtil.success(
                HttpStatus.OK,
                "Transfer successful",
                new TransferResponse(sourceAccount, destinationAccount, balance)
        );
    }

    @GetMapping("/mini-statement")
    public ResponseEntity<ApiResponse<List<Transaction>>> miniStatement(
            @AuthenticationPrincipal String customerId) {

        List<Transaction> transactions = accountService.miniStatement(customerId);
        return ResponseUtil.success(
                HttpStatus.OK,
                "Mini statement retrieved",
                transactions
        );
    }

    @GetMapping("/transaction/{transactionId}")
    public ResponseEntity<ApiResponse<Transaction>> findTransaction(
            @PathVariable String transactionId) {

        Transaction transaction = accountService.findTransaction(transactionId);
        return ResponseUtil.success(
                HttpStatus.OK,
                "Transaction retrieved",
                transaction
        );
    }
}
