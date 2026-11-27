package com.polishpro.backend.event;

import java.time.LocalDate;
import java.util.List;

public record BookingApprovedEvent(
        Long bookingId,
        String customerName,
        String customerEmail,
        LocalDate confirmedDate,
        String address,
        List<String> lines,
        Integer total) {}