// config/DataLoader.java

package com.urbanissue.tracker.config;
 
import com.urbanissue.tracker.entity.User;

import com.urbanissue.tracker.enums.Role;

import com.urbanissue.tracker.enums.UserStatus;

import com.urbanissue.tracker.repository.UserRepository;

import org.slf4j.Logger;

import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Value;

import org.springframework.boot.CommandLineRunner;

import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.stereotype.Component;
 
@Component

public class DataLoader implements CommandLineRunner {
 
    private static final Logger log = LoggerFactory.getLogger(DataLoader.class);
 
    private final UserRepository userRepository;

    private final PasswordEncoder passwordEncoder;
 
    @Value("${app.admin.name}") private String adminName;

    @Value("${app.admin.email}") private String adminEmail;

    @Value("${app.admin.password}") private String adminPassword;
 
    public DataLoader(UserRepository userRepository, PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;

        this.passwordEncoder = passwordEncoder;

    }
 
    @Override

    public void run(String... args) {

        if (!userRepository.existsByEmail(adminEmail)) {

            User admin = User.builder()

                .name(adminName).email(adminEmail)

                .password(passwordEncoder.encode(adminPassword))

                .role(Role.ADMIN).status(UserStatus.ACTIVE)

                .emailVerified(true).mustChangePassword(false)

                .build();

            userRepository.save(admin);

            log.info("Admin seeded: {}", adminEmail);

        }

    }

}
 