package com.polishpro.backend.dto;

public record BookingItemResponse(
        String serviceName,
        String categoryTitle,
        Integer price,
        Integer quantity) {}