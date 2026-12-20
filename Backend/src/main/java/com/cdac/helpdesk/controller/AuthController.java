package com.cdac.helpdesk.controller;

import com.cdac.helpdesk.dto.AuthResponse;
import com.cdac.helpdesk.dto.LoginRequest;
import com.cdac.helpdesk.dto.RegisterRequest;
import com.cdac.helpdesk.entity.Role;
import com.cdac.helpdesk.entity.User;
import com.cdac.helpdesk.repository.UserRepository;
import com.cdac.helpdesk.security.JwtService;
import jakarta.validation.Valid;
import java.time.Instant;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {
    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final JwtService jwt;

    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest r) {
        String email = r.email().trim().toLowerCase();
        if (users.existsByEmail(email))
            return ResponseEntity.status(409).body(Map.of("message", "Account already exists"));
        users.save(User.builder().fullName(r.fullName().trim()).email(email).phone(r.phone())
            .passwordHash(encoder.encode(r.password()))
            .role(Role.CUSTOMER) // self-registration is ALWAYS a customer
            .active(true).createdAt(Instant.now()).build());
        return ResponseEntity.status(201).body(Map.of("message", "Registered"));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest r) {
        User u = users.findByEmail(r.email().trim().toLowerCase())
            .filter(User::isActive)
            .filter(x -> encoder.matches(r.password(), x.getPasswordHash()))
            .orElse(null);
        if (u == null) // same message for wrong email or wrong password
            return ResponseEntity.status(401).body(Map.of("message", "Invalid email or password"));
        return ResponseEntity.ok(new AuthResponse(jwt.generate(u), u.getFullName(), u.getRole().name()));
    }
}
