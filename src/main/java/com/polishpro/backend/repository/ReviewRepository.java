package com.polishpro.backend.repository;

import com.polishpro.backend.entity.Review;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReviewRepository extends JpaRepository<Review, Long> {

    // Loads each review with its booking and customer, so the name is available
    @EntityGraph(attributePaths = {"booking", "booking.customer"})
    List<Review> findTop20ByOrderByCreatedAtDesc();
}