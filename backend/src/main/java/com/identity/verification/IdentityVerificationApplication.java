package com.identity.verification;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class IdentityVerificationApplication {
    public static void main(String[] args) {
        SpringApplication.run(IdentityVerificationApplication.class, args);
    }
}
