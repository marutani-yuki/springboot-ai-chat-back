package com.example.springboot_test.dto;

import jakarta.validation.constraints.NotBlank;

public record AuthResponse(@NotBlank Long id, @NotBlank String name) {
    
}
