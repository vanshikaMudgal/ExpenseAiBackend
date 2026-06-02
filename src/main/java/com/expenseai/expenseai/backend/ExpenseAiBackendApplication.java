package com.expenseai.expenseai.backend;


import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * ExpenseAI Backend Application
 *
 * Main Spring Boot application class for the ExpenseAI personal finance management backend.
 * Provides REST APIs for transaction management, budget tracking, and financial analytics.
 */
@SpringBootApplication
@EnableJpaAuditing
public class ExpenseAiBackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(ExpenseAiBackendApplication.class, args);
    }

    /**
     * Initialize application info
     */
    @Bean
    public ApplicationInfo applicationInfo() {
        return new ApplicationInfo();
    }

    /**
     * Application info bean
     */
    public static class ApplicationInfo {
        public String getName() {
            return "ExpenseAI Backend";
        }

        public String getDescription() {
            return "Personal Finance Management API";
        }

        public String getVersion() {
            return "1.0.0";
        }
    }
}

