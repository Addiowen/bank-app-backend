package com.owen.bankappbackend.common;

import org.springframework.stereotype.Component;

import java.util.concurrent.ThreadLocalRandom;

@Component
public class CustomerIdGenerator {

    private static final String PREFIX = "CUS";

    /**
     * Generate a random 6-digit customer ID like CUS123456
     */
    public String generateCustomerId() {
        int number = ThreadLocalRandom.current().nextInt(100000, 1000000); // 6 digits
        return PREFIX + number;
    }
}
