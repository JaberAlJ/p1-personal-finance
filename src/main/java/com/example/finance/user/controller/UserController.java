package com.example.finance.user.controller;

import com.example.finance.user.domain.User;
import com.example.finance.user.dto.UpdateProfileRequest;
import com.example.finance.user.dto.UserProfileResponse;
import com.example.finance.user.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/users/me")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public ResponseEntity<UserProfileResponse> getProfile(
            Authentication authentication
    ) {
        User user = userService.getByEmail(authentication.getName());

        return ResponseEntity.ok(UserProfileResponse.from(user));
    }

    @PatchMapping
    public ResponseEntity<UserProfileResponse> updateProfile(
            Authentication authentication,
            @Valid @RequestBody UpdateProfileRequest request
    ) {
        User updatedUser = userService.updateProfile(
                userService.getByEmail(authentication.getName()).getId(),
                request
        );

        return ResponseEntity.ok(
                UserProfileResponse.from(updatedUser)
        );
    }
}