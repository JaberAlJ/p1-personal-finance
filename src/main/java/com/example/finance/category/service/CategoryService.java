package com.example.finance.category.service;

import com.example.finance.category.domain.*;
import com.example.finance.category.dto.*;
import com.example.finance.category.repository.CategoryRepository;
import com.example.finance.common.exception.*;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @Transactional
    public CategoryResponse create(
            UUID userId,
            CreateCategoryRequest request
    ) {
        String name = normalizeName(request.name());

        validateName(name);

        validateUniqueActiveName(
                userId,
                request.categoryType(),
                name,
                null
        );

        Category category = new Category(
                userId,
                name,
                request.categoryType()
        );

        try {
            return CategoryResponse.from(
                    categoryRepository.saveAndFlush(category)
            );
        } catch (DataIntegrityViolationException exception) {
            if (isActiveNameConflict(exception)) {
                throw new DuplicateResourceException(
                        "An active category with this name and type already exists."
                );
            }

            throw exception;
        }
    }

    @Transactional(readOnly = true)
    public List<CategoryResponse> findAll(UUID userId) {
        return categoryRepository
                .findAllByUserIdOrderByCreatedAtDescIdDesc(userId)
                .stream()
                .map(CategoryResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public CategoryResponse findById(
            UUID userId,
            UUID categoryId
    ) {
        return CategoryResponse.from(
                getOwnedCategory(userId, categoryId)
        );
    }

    @Transactional
    public CategoryResponse update(
            UUID userId,
            UUID categoryId,
            UpdateCategoryRequest request
    ) {
        Category category =
                getOwnedCategory(userId, categoryId);

        ensureActive(category);

        if (request.name() == null) {
            throw new IllegalArgumentException(
                    "Category name must be provided."
            );
        }

        String name = normalizeName(request.name());

        validateName(name);

        validateUniqueActiveName(
                userId,
                category.getCategoryType(),
                name,
                categoryId
        );

        category.rename(name);

        try {
            return CategoryResponse.from(
                    categoryRepository.saveAndFlush(category)
            );
        } catch (DataIntegrityViolationException exception) {
            if (isActiveNameConflict(exception)) {
                throw new DuplicateResourceException(
                        "An active category with this name and type already exists."
                );
            }

            throw exception;
        }
    }

    @Transactional
    public void deactivate(
            UUID userId,
            UUID categoryId
    ) {
        Category category =
                getOwnedCategory(userId, categoryId);

        ensureActive(category);

        category.deactivate();

        categoryRepository.saveAndFlush(category);
    }

    private Category getOwnedCategory(
            UUID userId,
            UUID categoryId
    ) {
        return categoryRepository
                .findByIdAndUserId(categoryId, userId)
                .orElseThrow(
                        () -> new ResourceNotFoundException(
                                "Category"
                        )
                );
    }

    private void ensureActive(Category category) {
        if (category.getStatus() != CategoryStatus.ACTIVE) {
            throw new InvalidResourceStateException(
                    "Inactive categories cannot be modified."
            );
        }
    }

    private void validateUniqueActiveName(
            UUID userId,
            CategoryType type,
            String name,
            UUID excludedCategoryId
    ) {
        boolean exists;

        if (excludedCategoryId == null) {
            exists =
                    categoryRepository
                            .existsByUserIdAndCategoryTypeAndStatusAndNameIgnoreCase(
                                    userId,
                                    type,
                                    CategoryStatus.ACTIVE,
                                    name
                            );
        } else {
            exists =
                    categoryRepository
                            .existsByUserIdAndCategoryTypeAndStatusAndNameIgnoreCaseAndIdNot(
                                    userId,
                                    type,
                                    CategoryStatus.ACTIVE,
                                    name,
                                    excludedCategoryId
                            );
        }

        if (exists) {
            throw new DuplicateResourceException(
                    "An active category with this name and type already exists."
            );
        }
    }

    private String normalizeName(String name) {
        return name.trim();
    }

    private void validateName(String name) {
        if (name.isBlank() || name.length() > 80) {
            throw new IllegalArgumentException(
                    "Category name must contain 1 to 80 characters."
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
                        && "uq_categories_active_name_type".equals(
                        sqlException.getServerErrorMessage()
                                .getConstraint()
                );
            }

            cause = cause.getCause();
        }

        return false;
    }
}