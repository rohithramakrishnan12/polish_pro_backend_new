package com.polishpro.backend.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ServiceItemUpdateRequest(
        @NotBlank String name,
        @NotNull @Min(1) Integer price) {}