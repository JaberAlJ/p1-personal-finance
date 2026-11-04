package com.example.finance.category.dto;

import jakarta.validation.constraints.Size;

public record UpdateCategoryRequest(

        @Size(max = 80)
        String name

) {
}