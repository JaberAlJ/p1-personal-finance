package com.example.finance.account.service;

import com.example.finance.account.domain.*;
import com.example.finance.account.dto.*;
import com.example.finance.account.repository.FinancialAccountRepository;
import com.example.finance.common.exception.*;
import com.example.finance.user.domain.User;
import com.example.finance.user.service.UserService;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
public class AccountService {

    private final FinancialAccountRepository accountRepository;
    private final UserService userService;

    public AccountService(
            FinancialAccountRepository accountRepository,
            UserService userService
    ) {
        this.accountRepository = accountRepository;
        this.userService = userService;
    }

    @Transactional
    public AccountResponse create(
            UUID userId,
            CreateAccountRequest request
    ) {
        userService.lockUserForFinancialChange(userId);

        String name = normalizeName(request.name());

        validateName(name);

        validateOpeningBalance(request.openingBalance());

        validateUniqueActiveName(userId, name, null);

        FinancialAccount account = new FinancialAccount(
                userId,
                name,
                request.accountType(),
                request.openingBalance()
        );

        try {
            return AccountResponse.from(
                    accountRepository.saveAndFlush(account)
            );
        } catch (DataIntegrityViolationException exception) {
            if (isActiveNameConflict(exception)) {
                throw new DuplicateResourceException(
                        "An active account with this name already exists."
                );
            }

            throw exception;
        }
    }

    @Transactional(readOnly = true)
    public List<AccountResponse> findAll(UUID userId) {
        return accountRepository
                .findAllByUserIdOrderByCreatedAtDescIdDesc(userId)
                .stream()
                .map(AccountResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public AccountResponse findById(
            UUID userId,
            UUID accountId
    ) {
        return AccountResponse.from(
                getOwnedAccount(userId, accountId)
        );
    }

    @Transactional
    public AccountResponse update(
            UUID userId,
            UUID accountId,
            UpdateAccountRequest request
    ) {
        FinancialAccount account =
                getOwnedAccount(userId, accountId);

        ensureActive(account);

        if (request.name() == null
                && request.accountType() == null
                && request.openingBalance() == null) {
            throw new IllegalArgumentException(
                    "At least one account field must be provided."
            );
        }

        String name = account.getName();

        if (request.name() != null) {
            name = normalizeName(request.name());
            validateName(name);
        }

        AccountType accountType =
                request.accountType() != null
                        ? request.accountType()
                        : account.getAccountType();

        BigDecimal openingBalance =
                request.openingBalance() != null
                        ? request.openingBalance()
                        : account.getOpeningBalance();

        validateOpeningBalance(openingBalance);

        validateUniqueActiveName(
                userId,
                name,
                accountId
        );

        account.update(
                name,
                accountType,
                openingBalance
        );

        try {
            return AccountResponse.from(
                    accountRepository.saveAndFlush(account)
            );
        } catch (DataIntegrityViolationException exception) {
            if (isActiveNameConflict(exception)) {
                throw new DuplicateResourceException(
                        "An active account with this name already exists."
                );
            }

            throw exception;
        }
    }

    @Transactional(readOnly = true)
    public AccountBalanceResponse getBalance(
            UUID userId,
            UUID accountId
    ) {
        FinancialAccount account =
                getOwnedAccount(userId, accountId);

        User user = userService.getById(userId);

        return new AccountBalanceResponse(
                account.getId(),
                account.getOpeningBalance(),
                account.getOpeningBalance(),
                user.getCurrencyCode()
        );
    }

    @Transactional
    public void archive(
            UUID userId,
            UUID accountId
    ) {
        FinancialAccount account =
                getOwnedAccount(userId, accountId);

        ensureActive(account);

        account.archive();

        accountRepository.saveAndFlush(account);
    }

    private FinancialAccount getOwnedAccount(
            UUID userId,
            UUID accountId
    ) {
        return accountRepository
                .findByIdAndUserId(accountId, userId)
                .orElseThrow(
                        () -> new ResourceNotFoundException(
                                "Financial account"
                        )
                );
    }

    private void ensureActive(FinancialAccount account) {
        if (account.getStatus() != AccountStatus.ACTIVE) {
            throw new InvalidResourceStateException(
                    "Archived accounts cannot be modified."
            );
        }
    }

    private void validateUniqueActiveName(
            UUID userId,
            String name,
            UUID excludedAccountId
    ) {
        boolean exists;

        if (excludedAccountId == null) {
            exists =
                    accountRepository
                            .existsByUserIdAndStatusAndNameIgnoreCase(
                                    userId,
                                    AccountStatus.ACTIVE,
                                    name
                            );
        } else {
            exists =
                    accountRepository
                            .existsByUserIdAndStatusAndNameIgnoreCaseAndIdNot(
                                    userId,
                                    AccountStatus.ACTIVE,
                                    name,
                                    excludedAccountId
                            );
        }

        if (exists) {
            throw new DuplicateResourceException(
                    "An active account with this name already exists."
            );
        }
    }

    private String normalizeName(String name) {
        return name.trim();
    }

    private void validateName(String name) {
        if (name.isBlank() || name.length() > 100) {
            throw new IllegalArgumentException(
                    "Account name must contain 1 to 100 characters."
            );
        }
    }

    private void validateOpeningBalance(BigDecimal balance) {
        if (balance == null) {
            throw new IllegalArgumentException(
                    "Opening balance is required."
            );
        }

        if (balance.scale() > 4
                || balance.precision() - balance.scale() > 15) {
            throw new IllegalArgumentException(
                    "Opening balance exceeds the supported precision."
            );
        }
    }

    private boolean isActiveNameConflict(
            DataIntegrityViolationException exception
    ) {
        Throwable cause = exception;

        while (cause != null) {
            if (cause instanceof org.postgresql.util.PSQLException sqlException) {
                return "23505".equals(sqlException.getSQLState())
                        && sqlException.getServerErrorMessage() != null
                        && "uq_financial_accounts_active_name".equals(
                        sqlException.getServerErrorMessage()
                                .getConstraint()
                );
            }

            cause = cause.getCause();
        }

        return false;
    }
}