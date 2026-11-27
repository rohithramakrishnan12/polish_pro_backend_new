package com.polishpro.backend.controller;

import com.polishpro.backend.dto.ReviewResponse;
import com.polishpro.backend.repository.ReviewRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/reviews")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewRepository reviewRepository;

    // Latest 20 reviews for the customer dashboard slider.
    // Only name, rating and message are returned. Email and phone stay private.
    @GetMapping
    public List<ReviewResponse> latest() {
        return reviewRepository.findTop20ByOrderByCreatedAtDesc().stream()
                .map(r -> new ReviewResponse(
                        r.getBooking().getCustomer().getName(),
                        r.getRating(),
                        r.getMessage()))
                .toList();
    }
}