package com.owen.bankappbackend.repository;

import com.owen.bankappbackend.model.Account;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface AccountRepository extends JpaRepository<Account, Long> {
    Optional<Account> findByAccountNumber(String accountNumber);
    @Query(value = "SELECT nextval('account_no_seq')", nativeQuery = true)
    Long getNextAccountSequence();

}

