package com.polishpro.backend.dto;

public record ServiceItemResponse(
        Long id,
        String name,
        Integer price,
        String imageKey,
        String imageUrl) {}