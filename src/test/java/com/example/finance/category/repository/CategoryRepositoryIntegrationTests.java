package com.example.finance.category.repository;

import com.example.finance.category.domain.*;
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

import static org.assertj.core.api.Assertions.*;

@DataJpaTest
@Testcontainers
@AutoConfigureTestDatabase(
        replace = AutoConfigureTestDatabase.Replace.NONE
)
class CategoryRepositoryIntegrationTests {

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
    private CategoryRepository categoryRepository;

    @Test
    void databaseRejectsDuplicateActiveCategoryNameAndType() {
        User user = userRepository.saveAndFlush(
                new User(
                        "category-test@example.com",
                        "encoded-test-password",
                        "OMR"
                )
        );

        categoryRepository.saveAndFlush(
                new Category(
                        user.getId(),
                        "Groceries",
                        CategoryType.EXPENSE
                )
        );

        assertThatThrownBy(() ->
                categoryRepository.saveAndFlush(
                        new Category(
                                user.getId(),
                                "groceries",
                                CategoryType.EXPENSE
                        )
                )
        ).isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void sameCategoryNameCanBeUsedForDifferentTypes() {
        User user = userRepository.saveAndFlush(
                new User(
                        "category-types@example.com",
                        "encoded-test-password",
                        "OMR"
                )
        );

        Category income = categoryRepository.saveAndFlush(
                new Category(
                        user.getId(),
                        "Other",
                        CategoryType.INCOME
                )
        );

        Category expense = categoryRepository.saveAndFlush(
                new Category(
                        user.getId(),
                        "Other",
                        CategoryType.EXPENSE
                )
        );

        assertThat(income.getId())
                .isNotEqualTo(expense.getId());
    }

    @Test
    void inactiveCategoryNameCanBeReused() {
        User user = userRepository.saveAndFlush(
                new User(
                        "category-archive@example.com",
                        "encoded-test-password",
                        "OMR"
                )
        );

        Category oldCategory = categoryRepository.saveAndFlush(
                new Category(
                        user.getId(),
                        "Travel",
                        CategoryType.EXPENSE
                )
        );

        oldCategory.deactivate();
        categoryRepository.saveAndFlush(oldCategory);

        Category newCategory = categoryRepository.saveAndFlush(
                new Category(
                        user.getId(),
                        "Travel",
                        CategoryType.EXPENSE
                )
        );

        assertThat(newCategory.getStatus())
                .isEqualTo(CategoryStatus.ACTIVE);
    }
}