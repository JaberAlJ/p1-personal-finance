package com.example.finance.user.dto;

import com.example.finance.user.domain.User;

import java.util.UUID;

public record UserProfileResponse(
        UUID id,
        String email,
        String currencyCode,
        String status
) {
    public static UserProfileResponse from(User user) {
        return new UserProfileResponse(
                user.getId(),
                user.getEmail(),
                user.getCurrencyCode(),
                user.getStatus().name()
        );
    }
}