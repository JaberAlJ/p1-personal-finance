package com.example.finance.category.controller;

import com.example.finance.category.dto.*;
import com.example.finance.category.service.CategoryService;
import com.example.finance.user.service.UserService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/categories")
public class CategoryController {

    private final CategoryService categoryService;
    private final UserService userService;

    public CategoryController(
            CategoryService categoryService,
            UserService userService
    ) {
        this.categoryService = categoryService;
        this.userService = userService;
    }

    @PostMapping
    public ResponseEntity<CategoryResponse> create(
            Authentication authentication,
            @Valid @RequestBody CreateCategoryRequest request
    ) {
        UUID userId = currentUserId(authentication);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(categoryService.create(userId, request));
    }

    @GetMapping
    public ResponseEntity<List<CategoryResponse>> findAll(
            Authentication authentication
    ) {
        UUID userId = currentUserId(authentication);

        return ResponseEntity.ok(
                categoryService.findAll(userId)
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<CategoryResponse> findById(
            Authentication authentication,
            @PathVariable UUID id
    ) {
        UUID userId = currentUserId(authentication);

        return ResponseEntity.ok(
                categoryService.findById(userId, id)
        );
    }

    @PatchMapping("/{id}")
    public ResponseEntity<CategoryResponse> update(
            Authentication authentication,
            @PathVariable UUID id,
            @Valid @RequestBody UpdateCategoryRequest request
    ) {
        UUID userId = currentUserId(authentication);

        return ResponseEntity.ok(
                categoryService.update(userId, id, request)
        );
    }

    @PostMapping("/{id}/deactivate")
    public ResponseEntity<Void> deactivate(
            Authentication authentication,
            @PathVariable UUID id
    ) {
        UUID userId = currentUserId(authentication);

        categoryService.deactivate(userId, id);

        return ResponseEntity.noContent().build();
    }

    private UUID currentUserId(Authentication authentication) {
        return userService
                .getByEmail(authentication.getName())
                .getId();
    }
}