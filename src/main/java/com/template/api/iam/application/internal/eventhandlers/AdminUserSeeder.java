package com.template.api.iam.application.internal.eventhandlers;

import java.util.Locale;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.template.api.iam.domain.model.aggregates.User;
import com.template.api.iam.domain.model.valueobjects.AccountRole;
import com.template.api.iam.infrastructure.persistence.jpa.repositories.UserRepository;

@Component
public class AdminUserSeeder {
    private static final Logger LOGGER = LoggerFactory.getLogger(AdminUserSeeder.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final String username;
    private final String password;

    AdminUserSeeder(UserRepository userRepository,
                    PasswordEncoder passwordEncoder,
                    @Value("${app.admin.username:}") String username,
                    @Value("${app.admin.password:}") String password) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.username = username;
        this.password = password;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void seed() {
        if (username.isBlank() || password.isBlank()) {
            LOGGER.warn("Admin seed skipped: app.admin.username / app.admin.password not configured");
            return;
        }
        if (password.length() < 8) {
            LOGGER.warn("Admin seed skipped: app.admin.password must be at least 8 characters");
            return;
        }

        var normalized = username.strip().toLowerCase(Locale.ROOT);
        if (userRepository.existsByUsername(normalized)) {
            LOGGER.info("Admin seed skipped: user '{}' already exists", normalized);
            return;
        }

        var admin = new User(normalized, passwordEncoder.encode(password), AccountRole.ADMIN);
        userRepository.save(admin);
        LOGGER.info("Admin user '{}' created", normalized);
    }
}
