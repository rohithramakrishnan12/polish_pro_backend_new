package com.polishpro.backend.controller;

import com.polishpro.backend.dto.BookingRequest;
import com.polishpro.backend.dto.BookingResponse;
import com.polishpro.backend.dto.ReviewRequest;
import com.polishpro.backend.service.BookingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;

    @PostMapping
    public ResponseEntity<BookingResponse> create(Authentication auth,
                                                  @Valid @RequestBody BookingRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(bookingService.create(auth.getName(), req));
    }

    @GetMapping("/mine")
    public List<BookingResponse> mine(Authentication auth) {
        return bookingService.getMine(auth.getName());
    }

    @PutMapping("/{id}/cancel")
    public BookingResponse cancel(Authentication auth, @PathVariable Long id) {
        return bookingService.cancel(auth.getName(), id);
    }

    @PostMapping("/{id}/review")
    public ResponseEntity<BookingResponse> review(Authentication auth,
                                                  @PathVariable Long id,
                                                  @Valid @RequestBody ReviewRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(bookingService.submitReview(auth.getName(), id, req));
    }
}