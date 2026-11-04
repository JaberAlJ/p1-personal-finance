package com.example.finance.category.service;

import com.example.finance.category.domain.*;
import com.example.finance.category.dto.*;
import com.example.finance.category.repository.CategoryRepository;
import com.example.finance.common.exception.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CategoryServiceTests {

    @Mock
    private CategoryRepository repository;

    private CategoryService service;

    private UUID userId;

    @BeforeEach
    void setUp() {
        service = new CategoryService(repository);
        userId = UUID.randomUUID();
    }

    @Test
    void createsExpenseCategory() {
        when(repository.saveAndFlush(any(Category.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        CategoryResponse response = service.create(
                userId,
                new CreateCategoryRequest(
                        "Groceries",
                        CategoryType.EXPENSE
                )
        );

        assertThat(response.name()).isEqualTo("Groceries");
        assertThat(response.categoryType())
                .isEqualTo(CategoryType.EXPENSE);
        assertThat(response.status())
                .isEqualTo(CategoryStatus.ACTIVE);
    }

    @Test
    void rejectsDuplicateActiveCategory() {
        when(repository.existsByUserIdAndCategoryTypeAndStatusAndNameIgnoreCase(
                userId,
                CategoryType.EXPENSE,
                CategoryStatus.ACTIVE,
                "Groceries"
        )).thenReturn(true);

        assertThatThrownBy(() -> service.create(
                userId,
                new CreateCategoryRequest(
                        "Groceries",
                        CategoryType.EXPENSE
                )
        )).isInstanceOf(DuplicateResourceException.class);

        verify(repository, never()).saveAndFlush(any());
    }

    @Test
    void cannotReadAnotherUsersCategory() {
        UUID categoryId = UUID.randomUUID();

        when(repository.findByIdAndUserId(categoryId, userId))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(userId, categoryId))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void deactivatesCategory() {
        Category category = new Category(
                userId,
                "Transport",
                CategoryType.EXPENSE
        );

        when(repository.findByIdAndUserId(category.getId(), userId))
                .thenReturn(Optional.of(category));

        service.deactivate(userId, category.getId());

        assertThat(category.getStatus())
                .isEqualTo(CategoryStatus.INACTIVE);

        verify(repository).saveAndFlush(category);
    }

    @Test
    void inactiveCategoryCannotBeRenamed() {
        Category category = new Category(
                userId,
                "Transport",
                CategoryType.EXPENSE
        );

        category.deactivate();

        when(repository.findByIdAndUserId(category.getId(), userId))
                .thenReturn(Optional.of(category));

        assertThatThrownBy(() -> service.update(
                userId,
                category.getId(),
                new UpdateCategoryRequest("Travel")
        )).isInstanceOf(InvalidResourceStateException.class);
    }
}