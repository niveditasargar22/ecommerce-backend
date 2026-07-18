package com.nivedita.ecommerce.controller;

import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import com.nivedita.ecommerce.dto.request.ReviewRequest;
import com.nivedita.ecommerce.dto.response.ReviewResponse;
import com.nivedita.ecommerce.service.ReviewService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/reviews")
@Validated
public class ReviewController {

    private final ReviewService reviewService;

    public ReviewController(
            ReviewService reviewService) {

        this.reviewService = reviewService;
    }

    // ==========================
    // Add Review
    // ==========================

    @PostMapping
    @PreAuthorize("hasRole('USER')")
    public ReviewResponse addReview(
            @Valid @RequestBody ReviewRequest request) {

        return reviewService.addReview(request);
    }

    // ==========================
    // Get Reviews By Product
    // ==========================

    @GetMapping("/product/{productId}")
    public List<ReviewResponse> getReviewsByProduct(
            @PathVariable Long productId) {

        return reviewService.getReviewsByProduct(productId);
    }

    // ==========================
    // Update Review
    // ==========================

    @PutMapping("/{reviewId}")
    @PreAuthorize("hasRole('USER')")
    public ReviewResponse updateReview(
            @PathVariable Long reviewId,
            @Valid @RequestBody ReviewRequest request) {

        return reviewService.updateReview(
                reviewId,
                request);
    }

    // ==========================
    // Delete Review
    // ==========================

    @DeleteMapping("/{reviewId}")
    @PreAuthorize("hasRole('USER')")
    public String deleteReview(
            @PathVariable Long reviewId) {

        reviewService.deleteReview(reviewId);

        return "Review deleted successfully.";
    }

}