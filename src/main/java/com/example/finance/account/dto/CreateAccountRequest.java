package com.example.finance.account.dto;

import com.example.finance.account.domain.AccountType;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record CreateAccountRequest(

        @NotBlank
        @Size(max = 100)
        String name,

        @NotNull
        AccountType accountType,

        @NotNull
        @Digits(integer = 15, fraction = 4)
        BigDecimal openingBalance

) {
}