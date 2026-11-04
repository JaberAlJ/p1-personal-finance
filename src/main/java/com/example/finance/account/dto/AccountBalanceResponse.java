package com.example.finance.account.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record AccountBalanceResponse(

        UUID accountId,
        BigDecimal openingBalance,
        BigDecimal currentBalance,
        String currencyCode

) {
}