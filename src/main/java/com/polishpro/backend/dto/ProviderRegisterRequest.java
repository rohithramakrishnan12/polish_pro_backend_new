package com.polishpro.backend.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record ProviderRegisterRequest(
        @NotBlank String name,
        @Email @NotBlank String email,
        @NotBlank
        @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*[^A-Za-z0-9\\s]).{8,64}$")
        String password,
        @NotBlank String phone,
        @Min(0) int experienceYears,
        @NotBlank String location) {}