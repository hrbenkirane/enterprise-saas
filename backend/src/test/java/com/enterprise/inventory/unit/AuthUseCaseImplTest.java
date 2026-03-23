package com.enterprise.inventory.unit;

import com.enterprise.inventory.application.dto.LoginRequest;
import com.enterprise.inventory.application.dto.LoginResponse;
import com.enterprise.inventory.application.dto.RegisterRequest;
import com.enterprise.inventory.application.usecase.AuthUseCaseImpl;
import com.enterprise.inventory.domain.model.User;
import com.enterprise.inventory.domain.port.out.UserRepository;
import com.enterprise.inventory.infrastructure.security.JwtTokenService;
import com.enterprise.inventory.infrastructure.security.PasswordHasher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthUseCaseImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private JwtTokenService jwtTokenService;

    @Mock
    private PasswordHasher passwordHasher;

    @InjectMocks
    private AuthUseCaseImpl authUseCase;

    private User sampleUser;

    @BeforeEach
    void setUp() {
        sampleUser = new User("admin", "admin@enterprise.com", "hashed_password", User.Role.ADMIN);
        sampleUser.setId(1L);
    }

    @Test
    void login_shouldReturnToken_whenCredentialsValid() {
        when(userRepository.findByUsername("admin")).thenReturn(Optional.of(sampleUser));
        when(passwordHasher.verify("admin123", "hashed_password")).thenReturn(true);
        when(jwtTokenService.generateToken("admin", "ADMIN")).thenReturn("jwt-token");
        when(jwtTokenService.getExpirySeconds()).thenReturn(3600L);

        LoginResponse result = authUseCase.login(new LoginRequest("admin", "admin123"));

        assertNotNull(result);
        assertEquals("jwt-token", result.token());
        assertEquals("admin", result.username());
        assertEquals("ADMIN", result.role());
    }

    @Test
    void login_shouldThrow_whenUserNotFound() {
        when(userRepository.findByUsername("unknown")).thenReturn(Optional.empty());

        assertThrows(SecurityException.class,
                () -> authUseCase.login(new LoginRequest("unknown", "password")));
    }

    @Test
    void login_shouldThrow_whenPasswordInvalid() {
        when(userRepository.findByUsername("admin")).thenReturn(Optional.of(sampleUser));
        when(passwordHasher.verify("wrong", "hashed_password")).thenReturn(false);

        assertThrows(SecurityException.class,
                () -> authUseCase.login(new LoginRequest("admin", "wrong")));
    }

    @Test
    void login_shouldThrow_whenAccountDisabled() {
        sampleUser.setActive(false);
        when(userRepository.findByUsername("admin")).thenReturn(Optional.of(sampleUser));

        assertThrows(SecurityException.class,
                () -> authUseCase.login(new LoginRequest("admin", "admin123")));
    }

    @Test
    void register_shouldCreateUserAndReturnToken() {
        when(userRepository.existsByUsername("newuser")).thenReturn(false);
        when(userRepository.existsByEmail("new@email.com")).thenReturn(false);
        when(passwordHasher.hash("password123")).thenReturn("hashed");

        User savedUser = new User("newuser", "new@email.com", "hashed", User.Role.USER);
        savedUser.setId(2L);
        when(userRepository.save(any())).thenReturn(savedUser);
        when(jwtTokenService.generateToken("newuser", "USER")).thenReturn("jwt-token");
        when(jwtTokenService.getExpirySeconds()).thenReturn(3600L);

        LoginResponse result = authUseCase.register(
                new RegisterRequest("newuser", "new@email.com", "password123", null));

        assertNotNull(result);
        assertEquals("jwt-token", result.token());
        assertEquals("newuser", result.username());
    }

    @Test
    void register_shouldThrow_whenUsernameExists() {
        when(userRepository.existsByUsername("admin")).thenReturn(true);

        assertThrows(IllegalArgumentException.class,
                () -> authUseCase.register(new RegisterRequest("admin", "new@email.com", "password123", null)));
    }

    @Test
    void register_shouldThrow_whenEmailExists() {
        when(userRepository.existsByUsername("newuser")).thenReturn(false);
        when(userRepository.existsByEmail("admin@enterprise.com")).thenReturn(true);

        assertThrows(IllegalArgumentException.class,
                () -> authUseCase.register(new RegisterRequest("newuser", "admin@enterprise.com", "password123", null)));
    }

    @Test
    void register_shouldThrow_whenPasswordTooShort() {
        assertThrows(IllegalArgumentException.class,
                () -> authUseCase.register(new RegisterRequest("newuser", "new@email.com", "12345", null)));
    }

    @Test
    void validateToken_shouldDelegateToJwtService() {
        when(jwtTokenService.validateToken("some-token")).thenReturn(true);

        assertTrue(authUseCase.validateToken("some-token"));
    }
}
