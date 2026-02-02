package com.psu.training;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main application class for PSU Training Management System.
 * 
 * This is a backend-first, domain-driven application for managing
 * training programs with strict business rules enforcement.
 */
@SpringBootApplication
public class TrainingManagementApplication {

    public static void main(String[] args) {
        SpringApplication.run(TrainingManagementApplication.class, args);
    }
}
