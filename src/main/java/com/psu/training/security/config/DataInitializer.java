package com.psu.training.security.config;

import com.psu.training.security.domain.Role;
import com.psu.training.security.domain.User;
import com.psu.training.security.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.HashSet;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (!userRepository.existsByUsername("admin")) {
            log.info("Seeding default admin user...");
            User admin = new User("admin", "admin@sail.in", passwordEncoder.encode("admin123"));
            admin.setRoles(new HashSet<>(Collections.singletonList(Role.ROLE_ADMIN)));
            userRepository.save(admin);
            log.info("Default admin user created: admin / admin123");
        }
    }
}
