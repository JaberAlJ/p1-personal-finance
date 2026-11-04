package com.example.finance.account.service;

import com.example.finance.account.domain.*;
import com.example.finance.account.dto.*;
import com.example.finance.account.repository.FinancialAccountRepository;
import com.example.finance.common.exception.*;
import com.example.finance.user.service.UserService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AccountServiceTests {

    @Mock
    private FinancialAccountRepository repository;

    @Mock
    private UserService userService;

    private AccountService service;

    private UUID userId;

    @BeforeEach
    void setUp() {
        service = new AccountService(repository, userService);
        userId = UUID.randomUUID();
    }

    @Test
    void createsAccountWithOpeningBalance() {
        when(repository.existsByUserIdAndStatusAndNameIgnoreCase(
                userId,
                AccountStatus.ACTIVE,
                "Main Bank"
        )).thenReturn(false);

        when(repository.saveAndFlush(any(FinancialAccount.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        AccountResponse response = service.create(
                userId,
                new CreateAccountRequest(
                        "Main Bank",
                        AccountType.BANK,
                        new BigDecimal("1500.0000")
                )
        );

        assertThat(response.name()).isEqualTo("Main Bank");
        assertThat(response.accountType()).isEqualTo(AccountType.BANK);
        assertThat(response.openingBalance())
                .isEqualByComparingTo("1500.0000");
        assertThat(response.status()).isEqualTo(AccountStatus.ACTIVE);

        verify(userService).lockUserForFinancialChange(userId);
        verify(repository).saveAndFlush(any(FinancialAccount.class));
    }

    @Test
    void rejectsDuplicateActiveAccountName() {
        when(repository.existsByUserIdAndStatusAndNameIgnoreCase(
                userId,
                AccountStatus.ACTIVE,
                "Savings"
        )).thenReturn(true);

        assertThatThrownBy(() -> service.create(
                userId,
                new CreateAccountRequest(
                        "Savings",
                        AccountType.SAVINGS,
                        BigDecimal.ZERO
                )
        )).isInstanceOf(DuplicateResourceException.class);

        verify(repository, never()).saveAndFlush(any());
    }

    @Test
    void rejectsExcessiveOpeningBalancePrecision() {
        assertThatThrownBy(() -> service.create(
                userId,
                new CreateAccountRequest(
                        "Cash",
                        AccountType.CASH,
                        new BigDecimal("100.12345")
                )
        )).isInstanceOf(IllegalArgumentException.class);

        verify(repository, never()).saveAndFlush(any());
    }

    @Test
    void cannotReadAnotherUsersAccount() {
        UUID accountId = UUID.randomUUID();

        when(repository.findByIdAndUserId(accountId, userId))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(userId, accountId))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void archivedAccountCannotBeUpdated() {
        FinancialAccount account = new FinancialAccount(
                userId,
                "Old Account",
                AccountType.BANK,
                BigDecimal.ZERO
        );

        account.archive();

        when(repository.findByIdAndUserId(account.getId(), userId))
                .thenReturn(Optional.of(account));

        assertThatThrownBy(() -> service.update(
                userId,
                account.getId(),
                new UpdateAccountRequest(
                        "New Name",
                        null,
                        null
                )
        )).isInstanceOf(InvalidResourceStateException.class);
    }

    @Test
    void archiveChangesAccountStatus() {
        FinancialAccount account = new FinancialAccount(
                userId,
                "Old Account",
                AccountType.BANK,
                BigDecimal.ZERO
        );

        when(repository.findByIdAndUserId(account.getId(), userId))
                .thenReturn(Optional.of(account));

        service.archive(userId, account.getId());

        assertThat(account.getStatus())
                .isEqualTo(AccountStatus.ARCHIVED);

        verify(repository).saveAndFlush(account);
    }
}