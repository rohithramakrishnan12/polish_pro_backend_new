package com.polishpro.backend.controller;

import com.polishpro.backend.dto.ApproveRequest;
import com.polishpro.backend.dto.BookingResponse;
import com.polishpro.backend.dto.RejectRequest;
import com.polishpro.backend.dto.VerifyRequest;
import com.polishpro.backend.service.BookingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/bookings")
@RequiredArgsConstructor
public class AdminBookingController {

    private final BookingService bookingService;

    @GetMapping
    public List<BookingResponse> all() {
        return bookingService.getAll();
    }

    @PutMapping("/{id}/verify")
    public BookingResponse verify(@PathVariable Long id, @RequestBody VerifyRequest req) {
        return bookingService.setVerified(id, req.verified());
    }

    @PutMapping("/{id}/approve")
    public BookingResponse approve(@PathVariable Long id,
                                   @Valid @RequestBody ApproveRequest req) {
        return bookingService.approve(id, req);
    }

    @PutMapping("/{id}/reject")
    public BookingResponse reject(@PathVariable Long id,
                                  @Valid @RequestBody RejectRequest req) {
        return bookingService.reject(id, req);
    }

    @PutMapping("/{id}/enable-review")
    public BookingResponse enableReview(@PathVariable Long id) {
        return bookingService.enableReview(id);
    }
}