package com.mazhai.security;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

/**
 * Minimal Security Application for testing authentication
 */
@SpringBootApplication
@EntityScan(basePackages = {"com.mazhai.meaf.entity"})
@EnableJpaRepositories(basePackages = {"com.mazhai.meaf.repository", "com.mazhai.meaf.repository"})
public class SecurityApplication {

    public static void main(String[] args) {
        SpringApplication.run(SecurityApplication.class, args);
    }
}
