package com.example.finance.account.repository;

import com.example.finance.account.domain.AccountStatus;
import com.example.finance.account.domain.FinancialAccount;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface FinancialAccountRepository
        extends JpaRepository<FinancialAccount, UUID> {

    Optional<FinancialAccount> findByIdAndUserId(
            UUID id,
            UUID userId
    );

    List<FinancialAccount> findAllByUserIdOrderByCreatedAtDescIdDesc(
            UUID userId
    );

    boolean existsByUserIdAndStatusAndNameIgnoreCase(
            UUID userId,
            AccountStatus status,
            String name
    );

    boolean existsByUserIdAndStatusAndNameIgnoreCaseAndIdNot(
            UUID userId,
            AccountStatus status,
            String name,
            UUID id
    );

    boolean existsByUserId(UUID userId);
}