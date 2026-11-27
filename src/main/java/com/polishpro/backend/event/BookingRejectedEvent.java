package com.polishpro.backend.event;

import java.time.LocalDate;
import java.util.List;

public record BookingRejectedEvent(
        Long bookingId,
        String customerName,
        String customerEmail,
        LocalDate preferredDate,
        List<String> lines,
        Integer total) {}