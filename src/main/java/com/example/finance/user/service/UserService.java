package com.example.finance.user.service;

import com.example.finance.account.repository.FinancialAccountRepository;
import com.example.finance.common.exception.EmailAlreadyRegisteredException;
import com.example.finance.common.exception.InvalidCurrencyException;
import com.example.finance.common.exception.InvalidProfileUpdateException;
import com.example.finance.user.domain.User;
import com.example.finance.user.dto.RegisterRequest;
import com.example.finance.user.dto.UpdateProfileRequest;
import com.example.finance.user.repository.UserRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.Currency;
import java.util.Locale;
import java.util.UUID;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final FinancialAccountRepository accountRepository;

    public UserService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            FinancialAccountRepository accountRepository
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.accountRepository = accountRepository;
    }

    @Transactional
    public User register(RegisterRequest request) {
        String email = normalizeEmail(request.email());
        String currencyCode = normalizeCurrency(request.currencyCode());

        if (request.password().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException(
                    "Password must not exceed 72 UTF-8 bytes."
            );
        }

        if (userRepository.existsByEmail(email)) {
            throw new EmailAlreadyRegisteredException();
        }

        String passwordHash = passwordEncoder.encode(request.password());
        User user = new User(email, passwordHash, currencyCode);

        try {
            return userRepository.saveAndFlush(user);
        } catch (DataIntegrityViolationException exception) {
            // The database uniqueness constraint also protects against races.
            throw new EmailAlreadyRegisteredException();
        }
    }

    @Transactional(readOnly = true)
    public User getById(UUID userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new IllegalStateException(
                        "Authenticated user no longer exists."
                ));
    }

    @Transactional(readOnly = true)
    public User getByEmail(String email) {
        String normalizedEmail = normalizeEmail(email);

        return userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new IllegalStateException(
                        "Authenticated user no longer exists."
                ));
    }

    @Transactional
    public User updateProfile(
            UUID userId,
            UpdateProfileRequest request
    ) {
        if (request.email() == null && request.currencyCode() == null) {
            throw new InvalidProfileUpdateException(
                    "At least one profile field must be provided."
            );
        }

        User user = userRepository.findByIdForUpdate(userId)
                .orElseThrow(() -> new IllegalStateException(
                        "Authenticated user no longer exists."
                ));

        if (request.email() != null) {
            String email = normalizeEmail(request.email());

            if (!email.equals(user.getEmail())
                    && userRepository.existsByEmail(email)) {
                throw new EmailAlreadyRegisteredException();
            }

            user.setEmail(email);
        }

        if (request.currencyCode() != null) {
            String requestedCurrency =
                    normalizeCurrency(request.currencyCode());

            if (!requestedCurrency.equals(user.getCurrencyCode())
                    && accountRepository.existsByUserId(userId)) {
                throw new InvalidProfileUpdateException(
                        "Currency cannot be changed after a financial account has been created."
                );
            }

            user.setCurrencyCode(requestedCurrency);
        }

        try {
            return userRepository.saveAndFlush(user);
        } catch (DataIntegrityViolationException exception) {
            throw new EmailAlreadyRegisteredException();
        }
    }

    @Transactional(propagation = org.springframework.transaction.annotation.Propagation.MANDATORY)
    public void lockUserForFinancialChange(UUID userId) {
        userRepository.findByIdForUpdate(userId)
                .orElseThrow(() -> new IllegalStateException(
                        "Authenticated user no longer exists."
                ));
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private String normalizeCurrency(String currencyCode) {
        String normalized = currencyCode.trim().toUpperCase(Locale.ROOT);

        try {
            Currency.getInstance(normalized);
            return normalized;
        } catch (IllegalArgumentException exception) {
            throw new InvalidCurrencyException();
        }
    }
}