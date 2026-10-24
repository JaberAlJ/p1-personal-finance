package com.example.finance.user.service;

import com.example.finance.common.exception.EmailAlreadyRegisteredException;
import com.example.finance.common.exception.InvalidCurrencyException;
import com.example.finance.user.domain.User;
import com.example.finance.user.dto.RegisterRequest;
import com.example.finance.user.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTests {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    @Test
    void registrationNormalizesEmailAndCurrencyAndStoresHash() {
        when(userRepository.existsByEmail("user@example.com"))
                .thenReturn(false);
        when(passwordEncoder.encode("a-strong-password"))
                .thenReturn("$2a$12$test-hash");
        when(userRepository.saveAndFlush(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        User user = userService.register(new RegisterRequest(
                " User@Example.com ",
                "a-strong-password",
                "omr"
        ));

        assertThat(user.getEmail()).isEqualTo("user@example.com");
        assertThat(user.getCurrencyCode()).isEqualTo("OMR");
        assertThat(user.getPasswordHash()).isEqualTo("$2a$12$test-hash");
        assertThat(user.getPasswordHash())
                .doesNotContain("a-strong-password");

        verify(passwordEncoder).encode("a-strong-password");
        verify(userRepository).saveAndFlush(any(User.class));
    }

    @Test
    void registrationRejectsDuplicateEmail() {
        when(userRepository.existsByEmail("user@example.com"))
                .thenReturn(true);

        assertThatThrownBy(() -> userService.register(
                new RegisterRequest(
                        "user@example.com",
                        "a-strong-password",
                        "OMR"
                )
        )).isInstanceOf(EmailAlreadyRegisteredException.class);

        verify(userRepository, never()).saveAndFlush(any());
        verify(passwordEncoder, never()).encode(any());
    }

    @Test
    void registrationRejectsUnsupportedCurrency() {
        assertThatThrownBy(() -> userService.register(
                new RegisterRequest(
                        "user@example.com",
                        "a-strong-password",
                        "ZZZ"
                )
        )).isInstanceOf(InvalidCurrencyException.class);

        verify(userRepository, never()).saveAndFlush(any());
    }

    @Test
    void registrationRejectsPasswordLongerThanBcryptByteLimit() {
        String password = "é".repeat(37); // 74 UTF-8 bytes

        assertThatThrownBy(() -> userService.register(
                new RegisterRequest(
                        "user@example.com",
                        password,
                        "OMR"
                )
        )).isInstanceOf(IllegalArgumentException.class);

        verify(userRepository, never()).saveAndFlush(any());
    }

    @Test
    void registrationTranslatesConcurrentEmailUniquenessConflict() {
        when(userRepository.existsByEmail("user@example.com"))
                .thenReturn(false);
        when(passwordEncoder.encode("a-strong-password"))
                .thenReturn("$2a$12$test-hash");
        when(userRepository.saveAndFlush(any(User.class)))
                .thenThrow(new DataIntegrityViolationException("unique"));

        assertThatThrownBy(() -> userService.register(
                new RegisterRequest(
                        "user@example.com",
                        "a-strong-password",
                        "OMR"
                )
        )).isInstanceOf(EmailAlreadyRegisteredException.class);
    }
}