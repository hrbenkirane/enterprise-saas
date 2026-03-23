package com.enterprise.inventory.application.usecase;

import com.enterprise.inventory.application.dto.LoginRequest;
import com.enterprise.inventory.application.dto.LoginResponse;
import com.enterprise.inventory.application.dto.RegisterRequest;
import com.enterprise.inventory.domain.model.User;
import com.enterprise.inventory.domain.port.in.AuthUseCase;
import com.enterprise.inventory.domain.port.out.UserRepository;
import com.enterprise.inventory.infrastructure.security.JwtTokenService;
import com.enterprise.inventory.infrastructure.security.PasswordHasher;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

@ApplicationScoped
@Transactional
public class AuthUseCaseImpl implements AuthUseCase {

    @Inject
    private UserRepository userRepository;

    @Inject
    private JwtTokenService jwtTokenService;

    @Inject
    private PasswordHasher passwordHasher;

    @Override
    public LoginResponse login(LoginRequest request) {
        if (request.username() == null || request.username().isBlank()) {
            throw new IllegalArgumentException("Username is required");
        }
        if (request.password() == null || request.password().isBlank()) {
            throw new IllegalArgumentException("Password is required");
        }

        User user = userRepository.findByUsername(request.username())
                .orElseThrow(() -> new SecurityException("Invalid username or password"));

        if (!user.isActive()) {
            throw new SecurityException("Account is disabled");
        }

        if (!passwordHasher.verify(request.password(), user.getPassword())) {
            throw new SecurityException("Invalid username or password");
        }

        String token = jwtTokenService.generateToken(user.getUsername(), user.getRole().name());
        long expiresAt = System.currentTimeMillis() / 1000 + jwtTokenService.getExpirySeconds();

        return new LoginResponse(token, user.getUsername(), user.getRole().name(), expiresAt);
    }

    @Override
    public LoginResponse register(RegisterRequest request) {
        if (request.username() == null || request.username().isBlank()) {
            throw new IllegalArgumentException("Username is required");
        }
        if (request.email() == null || request.email().isBlank()) {
            throw new IllegalArgumentException("Email is required");
        }
        if (request.password() == null || request.password().length() < 6) {
            throw new IllegalArgumentException("Password must be at least 6 characters");
        }

        if (userRepository.existsByUsername(request.username())) {
            throw new IllegalArgumentException("Username '" + request.username() + "' is already taken");
        }
        if (userRepository.existsByEmail(request.email())) {
            throw new IllegalArgumentException("Email '" + request.email() + "' is already registered");
        }

        User.Role role = User.Role.USER;
        if (request.role() != null && !request.role().isBlank()) {
            try {
                role = User.Role.valueOf(request.role().toUpperCase());
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("Invalid role: " + request.role());
            }
        }

        String hashedPassword = passwordHasher.hash(request.password());
        User user = new User(request.username(), request.email(), hashedPassword, role);
        User saved = userRepository.save(user);

        String token = jwtTokenService.generateToken(saved.getUsername(), saved.getRole().name());
        long expiresAt = System.currentTimeMillis() / 1000 + jwtTokenService.getExpirySeconds();

        return new LoginResponse(token, saved.getUsername(), saved.getRole().name(), expiresAt);
    }

    @Override
    public boolean validateToken(String token) {
        return jwtTokenService.validateToken(token);
    }
}
