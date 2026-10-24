package com.example.finance.user.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UpdateProfileRequest(
        @Email
        @Size(max = 254)
        String email,

        @Pattern(regexp = "^[A-Za-z]{3}$")
        String currencyCode
) {
}