package com.example.finance.account.repository;

import com.example.finance.account.domain.*;
import com.example.finance.user.domain.User;
import com.example.finance.user.repository.UserRepository;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.*;

@DataJpaTest
@Testcontainers
@AutoConfigureTestDatabase(
        replace = AutoConfigureTestDatabase.Replace.NONE
)
class FinancialAccountRepositoryIntegrationTests {

    @Container
    static PostgreSQLContainer<?> postgres =
            new PostgreSQLContainer<>("postgres:17-alpine")
                    .withDatabaseName("finance_test")
                    .withUsername("finance_test")
                    .withPassword("finance_test");

    @DynamicPropertySource
    static void configureDatabase(DynamicPropertyRegistry registry) {
        registry.add(
                "spring.datasource.url",
                postgres::getJdbcUrl
        );

        registry.add(
                "spring.datasource.username",
                postgres::getUsername
        );

        registry.add(
                "spring.datasource.password",
                postgres::getPassword
        );
    }

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private FinancialAccountRepository accountRepository;

    @Test
    void databaseRejectsDuplicateActiveNames() {
        User user = userRepository.saveAndFlush(
                new User(
                        "account-test@example.com",
                        "encoded-test-password",
                        "OMR"
                )
        );

        accountRepository.saveAndFlush(
                new FinancialAccount(
                        user.getId(),
                        "Savings",
                        AccountType.SAVINGS,
                        BigDecimal.ZERO
                )
        );

        assertThatThrownBy(() ->
                accountRepository.saveAndFlush(
                        new FinancialAccount(
                                user.getId(),
                                "savings",
                                AccountType.BANK,
                                BigDecimal.ZERO
                        )
                )
        ).isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void archivedAccountNameCanBeReused() {
        User user = userRepository.saveAndFlush(
                new User(
                        "archive-test@example.com",
                        "encoded-test-password",
                        "OMR"
                )
        );

        FinancialAccount oldAccount =
                new FinancialAccount(
                        user.getId(),
                        "Savings",
                        AccountType.SAVINGS,
                        BigDecimal.ZERO
                );

        accountRepository.saveAndFlush(oldAccount);

        oldAccount.archive();

        accountRepository.saveAndFlush(oldAccount);

        FinancialAccount newAccount =
                accountRepository.saveAndFlush(
                        new FinancialAccount(
                                user.getId(),
                                "Savings",
                                AccountType.SAVINGS,
                                BigDecimal.ZERO
                        )
                );

        assertThat(newAccount.getStatus())
                .isEqualTo(AccountStatus.ACTIVE);
    }
}