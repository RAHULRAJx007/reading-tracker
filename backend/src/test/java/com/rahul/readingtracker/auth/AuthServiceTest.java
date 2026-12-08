package com.rahul.readingtracker.auth;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.rahul.readingtracker.common.ConflictException;
import com.rahul.readingtracker.common.UnauthorizedException;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;

class AuthServiceTest {
    private UserRepository userRepository;
    private PasswordEncoder passwordEncoder;
    private JwtEncoder jwtEncoder;
    private AuthService authService;

    @BeforeEach
    void setUp() {
        userRepository = mock(UserRepository.class);
        passwordEncoder = mock(PasswordEncoder.class);
        jwtEncoder = mock(JwtEncoder.class);
        authService = new AuthService(userRepository, passwordEncoder, jwtEncoder);
    }

    @Test
    void registerRejectsDuplicateEmail() {
        when(userRepository.existsByEmailIgnoreCase("reader@example.com")).thenReturn(true);

        assertThrows(
                ConflictException.class,
                () -> authService.register(new AuthDtos.RegisterRequest("Reader", "Reader@Example.com", "secret123")));

        verify(userRepository, never()).save(org.mockito.ArgumentMatchers.any());
    }

    @Test
    void loginRejectsWrongPassword() {
        User user = new User("Reader", "reader@example.com", "encoded-hash");
        when(userRepository.findByEmailIgnoreCase("reader@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong-pass", "encoded-hash")).thenReturn(false);

        assertThrows(
                UnauthorizedException.class,
                () -> authService.login(new AuthDtos.LoginRequest("reader@example.com", "wrong-pass")));
    }
}
