package com.polishpro.backend.dto;

import jakarta.validation.constraints.NotBlank;

public record ServiceCategoryUpdateRequest(
        @NotBlank String title,
        String description) {}