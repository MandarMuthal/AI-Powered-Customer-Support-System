package com.cdac.helpdesk.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record RegisterRequest(
    @NotBlank String fullName,
    @Email @NotBlank String email,
    @Pattern(regexp = "^[0-9+ ]{10,15}$", message = "Phone must be 10-15 digits") String phone,
    @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^A-Za-z0-9]).{8,}$",
             message = "Password needs 8+ characters with upper, lower, digit and special character") String password) {}
