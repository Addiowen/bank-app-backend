package com.owen.bankappbackend.common;

import com.owen.bankappbackend.repository.AccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AccountNumberGenerator {

    private static final String BANK_CODE = "012";
    private static final String BRANCH_CODE = "001";

    private final AccountRepository accountRepository;

    public String generateAccountNumber() {
        Long seq = accountRepository.getNextAccountSequence();

        String sequencePart = String.format("%09d", seq);
        String base = BANK_CODE + BRANCH_CODE + sequencePart;

        int checkDigit = calculateLuhn(base);

        return base + checkDigit;
    }

    // Luhn algorithm
    private int calculateLuhn(String number) {
        int sum = 0;
        boolean alternate = false;

        for (int i = number.length() - 1; i >= 0; i--) {
            int n = Character.getNumericValue(number.charAt(i));
            if (alternate) {
                n *= 2;
                if (n > 9) n -= 9;
            }
            sum += n;
            alternate = !alternate;
        }
        return (10 - (sum % 10)) % 10;
    }
}

