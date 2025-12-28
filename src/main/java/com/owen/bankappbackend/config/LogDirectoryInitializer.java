package com.owen.bankappbackend.config;

import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Component
public class LogDirectoryInitializer {

    @PostConstruct
    public void init() {
        Path logDir = Paths.get("logs");
        try {
            Files.createDirectories(logDir);
        } catch (IOException e) {
            throw new RuntimeException("Could not create log directory", e);
        }
    }
}

