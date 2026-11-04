package com.example.finance.category.dto;

import com.example.finance.category.domain.Category;
import com.example.finance.category.domain.CategoryType;
import com.example.finance.category.domain.CategoryStatus;

import java.time.Instant;
import java.util.UUID;

public record CategoryResponse(

        UUID id,
        String name,
        CategoryType categoryType,
        CategoryStatus status,
        Instant createdAt,
        Instant updatedAt

) {

    public static CategoryResponse from(Category category) {
        return new CategoryResponse(
                category.getId(),
                category.getName(),
                category.getCategoryType(),
                category.getStatus(),
                category.getCreatedAt(),
                category.getUpdatedAt()
        );
    }
}