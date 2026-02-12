package com.psu.training;

import com.psu.training.migration.config.MigrationProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

/**
 * Main application class for PSU Training Management System.
 * 
 * This is a backend-first, domain-driven application for managing
 * training programs with strict business rules enforcement.
 */
@SpringBootApplication
@EnableConfigurationProperties(MigrationProperties.class)
public class TrainingManagementApplication {

    public static void main(String[] args) {
        SpringApplication.run(TrainingManagementApplication.class, args);
    }
}
