package com.polishpro.backend.dto;

public record ServiceCategoryResponse(
        Long id,
        String code,
        String title,
        String description,
        String imageKey) {}