package com.example.finance.category.dto;

import com.example.finance.category.domain.CategoryType;
import jakarta.validation.constraints.*;

public record CreateCategoryRequest(

        @NotBlank
        @Size(max = 80)
        String name,

        @NotNull
        CategoryType categoryType

) {
}