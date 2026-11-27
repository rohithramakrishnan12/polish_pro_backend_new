package com.polishpro.backend.dto;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record ApproveRequest(
        @NotNull @FutureOrPresent LocalDate confirmedDate,
        @NotBlank @Size(max = 100) String confirmedName) {}