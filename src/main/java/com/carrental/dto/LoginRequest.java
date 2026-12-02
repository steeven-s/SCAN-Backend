
package com.carrental.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;

import java.util.regex.Pattern;

public class LoginRequest {

    @NotBlank(message = "Email or phone number is required")
    private String identifier;

    @NotBlank(message = "Password is required")
    private String password;

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private static final Pattern PHONE_PATTERN =
            Pattern.compile("^\\+?[1-9]\\d{9,14}$");

    @AssertTrue(message = "Enter a valid email address or phone number")
    public boolean isIdentifierValid() {

        if (identifier == null || identifier.trim().isEmpty()) {
            return true; // @NotBlank handles this
        }

        String value = identifier.trim();

        // Email validation
        if (value.contains("@")) {
            return EMAIL_PATTERN.matcher(value).matches();
        }

        // Phone validation: allow spaces, hyphens and parentheses
        value = value.replaceAll("[\\s()-]", "");

        return PHONE_PATTERN.matcher(value).matches();
    }

    public String getIdentifier() {
        return identifier;
    }

    public void setIdentifier(String identifier) {
        this.identifier = identifier;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
