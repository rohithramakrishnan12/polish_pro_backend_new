package com.polishpro.backend.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.time.LocalDate;
import java.util.List;

public record BookingRequest(
        @NotBlank @Pattern(regexp = "^\\+?[0-9]{10,13}$") String phone,
        @NotBlank @Size(max = 500) String address,
        @NotNull @FutureOrPresent LocalDate preferredDate,
        @NotEmpty List<@Valid BookingItemRequest> items) {}