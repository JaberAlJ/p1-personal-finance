package com.example.finance.category.repository;

import com.example.finance.category.domain.Category;
import com.example.finance.category.domain.CategoryStatus;
import com.example.finance.category.domain.CategoryType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CategoryRepository extends JpaRepository<Category, UUID> {

    Optional<Category> findByIdAndUserId(
            UUID id,
            UUID userId
    );

    List<Category> findAllByUserIdOrderByCreatedAtDescIdDesc(
            UUID userId
    );

    boolean existsByUserIdAndCategoryTypeAndStatusAndNameIgnoreCase(
            UUID userId,
            CategoryType categoryType,
            CategoryStatus status,
            String name
    );

    boolean existsByUserIdAndCategoryTypeAndStatusAndNameIgnoreCaseAndIdNot(
            UUID userId,
            CategoryType categoryType,
            CategoryStatus status,
            String name,
            UUID id
    );
}