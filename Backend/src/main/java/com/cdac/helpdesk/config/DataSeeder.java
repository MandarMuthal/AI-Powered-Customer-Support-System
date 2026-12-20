package com.cdac.helpdesk.config;

import com.cdac.helpdesk.entity.Role;
import com.cdac.helpdesk.entity.User;
import com.cdac.helpdesk.repository.UserRepository;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/** Creates the first admin account at startup. Admins are never created from the register page. */
@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {
    private final UserRepository users;
    private final PasswordEncoder encoder;
    @Value("${app.admin.email}") private String adminEmail;
    @Value("${app.admin.password}") private String adminPassword;

    @Override
    public void run(String... args) {
        if (!users.existsByEmail(adminEmail)) {
            users.save(User.builder().fullName("System Admin").email(adminEmail)
                .passwordHash(encoder.encode(adminPassword)).role(Role.ADMIN)
                .active(true).createdAt(Instant.now()).build());
        }
    }
}
