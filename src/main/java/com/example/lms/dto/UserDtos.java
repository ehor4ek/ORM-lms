package com.example.lms.dto;

import com.example.lms.entity.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public final class UserDtos {
    private UserDtos() {
    }

    public record UserRequest(
            @NotBlank @Size(max = 100) String name,
            @NotBlank @Email @Size(max = 150) String email,
            @NotNull Role role) {
    }

    public record ProfileRequest(
            @Size(max = 2000) String bio,
            @Size(max = 300) String avatarUrl) {
    }

    public record UserResponse(Long id, String name, String email, Role role, String bio, String avatarUrl) {
    }
}
