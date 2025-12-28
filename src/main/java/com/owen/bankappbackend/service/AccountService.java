package com.owen.bankappbackend.service;

import com.owen.bankappbackend.exception.AccountNotFoundException;
import com.owen.bankappbackend.exception.InsufficientBalanceException;
import com.owen.bankappbackend.exception.InvalidAmountException;
import com.owen.bankappbackend.model.Account;
import com.owen.bankappbackend.model.Customer;
import com.owen.bankappbackend.model.Transaction;
import com.owen.bankappbackend.repository.AccountRepository;
import com.owen.bankappbackend.repository.CustomerRepository;
import com.owen.bankappbackend.repository.TransactionRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AccountService {

    private final CustomerRepository customerRepository;
    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;

    public BigDecimal getBalance(String customerId) {
        Customer customer = customerRepository.findByCustomerId(customerId)
                .orElseThrow(() -> new AccountNotFoundException("Customer not found"));
        return customer.getAccount().getBalance();
    }

    @Transactional
    public BigDecimal deposit(String customerId, BigDecimal amount) {
        validateAmount(amount);

        Customer customer = customerRepository.findByCustomerId(customerId)
                .orElseThrow(() -> new AccountNotFoundException("Customer not found"));

        Account account = customer.getAccount();
        account.setBalance(account.getBalance().add(amount));
        accountRepository.save(account);

        saveTransaction(account, null, amount, "DEPOSIT");

        return account.getBalance();
    }

    @Transactional
    public BigDecimal withdraw(String customerId, BigDecimal amount) {
        validateAmount(amount);

        Customer customer = customerRepository.findByCustomerId(customerId)
                .orElseThrow(() -> new AccountNotFoundException("Customer not found"));

        Account account = customer.getAccount();

        if (account.getBalance().compareTo(amount) < 0) {
            throw new InsufficientBalanceException("Insufficient balance");
        }

        account.setBalance(account.getBalance().subtract(amount));
        accountRepository.save(account);

        saveTransaction(null, account, amount, "WITHDRAWAL");

        return account.getBalance();
    }

    @Transactional
    public BigDecimal transfer(String customerId, String destinationAccountNumber, BigDecimal amount) {
        validateAmount(amount);

        Customer sender = customerRepository.findByCustomerId(customerId)
                .orElseThrow(() -> new AccountNotFoundException("Customer not found"));

        Account source = sender.getAccount();
        Account destination = accountRepository.findByAccountNumber(destinationAccountNumber)
                .orElseThrow(() -> new AccountNotFoundException("Destination account not found"));

        if (source.getBalance().compareTo(amount) < 0) {
            throw new InsufficientBalanceException("Insufficient balance");
        }

        source.setBalance(source.getBalance().subtract(amount));
        destination.setBalance(destination.getBalance().add(amount));

        accountRepository.save(source);
        accountRepository.save(destination);

        saveTransaction(source, destination, amount, "TRANSFER");

        return source.getBalance();
    }

    public List<Transaction> miniStatement(String customerId) {
        Customer customer = customerRepository.findByCustomerId(customerId)
                .orElseThrow(() -> new AccountNotFoundException("Customer not found"));

        String accountNumber = customer.getAccount().getAccountNumber();

        return transactionRepository
                .findTop10BySourceAccountOrDestinationAccountOrderByCreatedAtDesc(
                        accountNumber,
                        accountNumber
                );
    }

    public Transaction findTransaction(String transactionId) {
        return transactionRepository.findByTransactionId(transactionId)
                .orElseThrow(() ->
                        new AccountNotFoundException("Transaction with ID " + transactionId + " not found")
                );
    }

    private void validateAmount(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidAmountException("Amount must be greater than zero");
        }
    }

    private void saveTransaction(Account source, Account destination, BigDecimal amount, String type) {
        Transaction tx = new Transaction();
        tx.setTransactionId(UUID.randomUUID().toString());
        tx.setType(type);
        tx.setAmount(amount);
        if (source != null) tx.setSourceAccount(source.getAccountNumber());
        if (destination != null) tx.setDestinationAccount(destination.getAccountNumber());
        if (source != null) tx.setBalanceAfter(source.getBalance());
        if (destination != null && "TRANSFER".equals(type)) tx.setBalanceAfter(destination.getBalance());

        transactionRepository.save(tx);
    }

    public String getAccountNumber(String customerId) {
        Customer customer = customerRepository.findByCustomerId(customerId)
                .orElseThrow(() -> new RuntimeException("Customer not found"));
        return customer.getAccount().getAccountNumber();
    }
}
