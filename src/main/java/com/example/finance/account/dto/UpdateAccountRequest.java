package com.example.finance.account.dto;

import com.example.finance.account.domain.AccountType;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record UpdateAccountRequest(

        @Size(max = 100)
        String name,

        AccountType accountType,

        @Digits(integer = 15, fraction = 4)
        BigDecimal openingBalance

) {
}