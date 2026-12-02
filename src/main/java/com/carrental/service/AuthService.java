package com.carrental.service;

import java.util.Locale;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.carrental.dto.LoginRequest;
import com.carrental.dto.LoginResponse;
import com.carrental.entity.User;
import com.carrental.repository.UserRepository;
import com.carrental.security.JwtService;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }


public LoginResponse login(LoginRequest request) {

    String identifier = request.getIdentifier().trim();

    User user;

    if (identifier.contains("@")) {

        // Login using email
        String email = identifier.toLowerCase(Locale.ROOT);

        user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.UNAUTHORIZED,
                                "Invalid email/phone or password"
                        )
                );

    } else {

        // Login using phone number
        String phone = identifier.replaceAll("[\\s()-]", "");

        user = userRepository.findByPhone(phone)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.UNAUTHORIZED,
                                "Invalid email/phone or password"
                        )
                );
    }

    // Check whether account is active
    if (!user.isEnabled()) {
        throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Your account is disabled"
        );
    }

    // Verify password using BCrypt
    boolean passwordMatches = passwordEncoder.matches(
            request.getPassword(),
            user.getPassword()
    );

    if (!passwordMatches) {
        throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Invalid email/phone or password"
        );
    }

    // Generate JWT
    String token = jwtService.generateToken(user);

    return new LoginResponse(
            token,
            "Bearer",
            900,
            user.getId(),
            user.getFullName(),
            user.getEmail(),
            user.getRole()
    );
}


}