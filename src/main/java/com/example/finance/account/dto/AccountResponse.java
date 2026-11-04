package com.example.finance.account.dto;

import com.example.finance.account.domain.FinancialAccount;
import com.example.finance.account.domain.AccountType;
import com.example.finance.account.domain.AccountStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record AccountResponse(

        UUID id,
        String name,
        AccountType accountType,
        BigDecimal openingBalance,
        AccountStatus status,
        Instant createdAt,
        Instant updatedAt

) {

    public static AccountResponse from(FinancialAccount account) {
        return new AccountResponse(
                account.getId(),
                account.getName(),
                account.getAccountType(),
                account.getOpeningBalance(),
                account.getStatus(),
                account.getCreatedAt(),
                account.getUpdatedAt()
        );
    }
}