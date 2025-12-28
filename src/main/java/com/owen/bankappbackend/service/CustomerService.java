package com.owen.bankappbackend.service;

import com.owen.bankappbackend.common.AccountNumberGenerator;
import com.owen.bankappbackend.common.CustomerIdGenerator;
import com.owen.bankappbackend.dto.RegisterRequest;
import com.owen.bankappbackend.dto.RegisterResponse;
import com.owen.bankappbackend.model.Account;
import com.owen.bankappbackend.model.Customer;
import com.owen.bankappbackend.repository.CustomerRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor
public class CustomerService implements UserDetailsService {

    private final CustomerRepository customerRepository;
    private final PasswordEncoder passwordEncoder;
    private final AccountNumberGenerator accountNumberGenerator;
    private final CustomerIdGenerator customerIdGenerator;

    @Transactional
    public RegisterResponse register(RegisterRequest request) {

        // Check if email already exists
        if (customerRepository.existsByEmail(request.email())) {
            throw new IllegalArgumentException("Email is already registered");
        }

        // Generate unique customerId
        String customerId;
        do {
            customerId = customerIdGenerator.generateCustomerId();
        } while (customerRepository.existsByCustomerId(customerId));

        Customer customer = new Customer();
        customer.setCustomerId(customerId);
        customer.setName(request.name());
        customer.setEmail(request.email());

        // Generate 4-digit PIN
        String rawPin = String.valueOf(ThreadLocalRandom.current().nextInt(1000, 10000));
        customer.setPin(passwordEncoder.encode(rawPin));

        // Create account
        Account account = new Account();
        account.setAccountNumber(accountNumberGenerator.generateAccountNumber());
        account.setCustomer(customer);
        account.setBalance(BigDecimal.ZERO);

        customer.setAccount(account);

        customerRepository.save(customer);

        return RegisterResponse.builder()
                .customerId(customerId)
                .pin(rawPin)
                .build();
    }

    @Override
    public UserDetails loadUserByUsername(String customerId) throws UsernameNotFoundException {
        Customer customer = customerRepository.findByCustomerId(customerId)
                .orElseThrow(() -> new UsernameNotFoundException("Customer not found"));

        return User.builder()
                .username(customer.getCustomerId())
                .password(customer.getPin()) // encoded PIN
                .authorities(Collections.emptyList())
                .build();
    }
}
