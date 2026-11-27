package com.polishpro.backend.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record BookingResponse(
        Long id,
        String customerName,
        String customerEmail,
        String phone,
        String address,
        LocalDate preferredDate,
        LocalDate confirmedDate,
        String confirmedName,
        String remarks,
        boolean reviewEnabled,
        Integer rating,
        String reviewMessage,
        String status,
        boolean verified,
        Integer total,
        LocalDateTime createdAt,
        List<BookingItemResponse> items) {}