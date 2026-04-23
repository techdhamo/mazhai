package com.mazhai.meaf;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * MEAF: Mazhai Entitlement & Authorization Framework
 * Spring Boot Backend Application
 */
@SpringBootApplication
@EnableCaching
@EnableAsync
public class MeafBackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(MeafBackendApplication.class, args);
    }
}
