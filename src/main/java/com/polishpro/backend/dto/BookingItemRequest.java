package com.polishpro.backend.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record BookingItemRequest(
        @NotNull Long itemId,
        @NotNull @Min(1) @Max(99) Integer quantity) {}