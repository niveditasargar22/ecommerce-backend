package com.nivedita.ecommerce.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.nivedita.ecommerce.dto.request.ReviewRequest;
import com.nivedita.ecommerce.dto.response.ReviewResponse;
import com.nivedita.ecommerce.entity.Product;
import com.nivedita.ecommerce.entity.Review;
import com.nivedita.ecommerce.entity.User;
import com.nivedita.ecommerce.exception.ProductNotFoundException;
import com.nivedita.ecommerce.exception.ReviewAlreadyExistsException;
import com.nivedita.ecommerce.exception.ReviewNotFoundException;
import com.nivedita.ecommerce.repository.ProductRepository;
import com.nivedita.ecommerce.repository.ReviewRepository;
import com.nivedita.ecommerce.repository.UserRepository;

@Service
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public ReviewService(
            ReviewRepository reviewRepository,
            ProductRepository productRepository,
            UserRepository userRepository) {

        this.reviewRepository = reviewRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
    }

    // ==========================
    // Add Review
    // ==========================

    public ReviewResponse addReview(
            ReviewRequest request) {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        String email = authentication.getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow();

        Product product =
                productRepository.findById(request.getProductId())
                        .orElseThrow(() ->
                                new ProductNotFoundException(
                                        "Product not found"));

        if (reviewRepository
                .findByUserAndProduct(user, product)
                .isPresent()) {

            throw new ReviewAlreadyExistsException(
                    "You have already reviewed this product.");
        }

        Review review = new Review();

        review.setUser(user);
        review.setProduct(product);
        review.setRating(request.getRating());
        review.setComment(request.getComment());
        review.setReviewDate(LocalDateTime.now());

        review = reviewRepository.save(review);

        ReviewResponse response =
                new ReviewResponse();

        response.setReviewId(review.getId());
        response.setUserName(
                user.getFirstName() + " " + user.getLastName());
        response.setProductId(product.getId());
        response.setRating(review.getRating());
        response.setComment(review.getComment());
        response.setReviewDate(review.getReviewDate());
        response.setMessage("Review added successfully.");

        return response;
    }

    // ==========================
    // Get Reviews By Product
    // ==========================

    public List<ReviewResponse> getReviewsByProduct(
            Long productId) {

        Product product =
                productRepository.findById(productId)
                        .orElseThrow(() ->
                                new ProductNotFoundException(
                                        "Product not found"));

        List<Review> reviews =
                reviewRepository.findByProduct(product);

        List<ReviewResponse> responses =
                new ArrayList<>();

        for (Review review : reviews) {

            ReviewResponse response =
                    new ReviewResponse();

            response.setReviewId(review.getId());
            response.setUserName(
                    review.getUser().getFirstName()
                    + " "
                    + review.getUser().getLastName());

            response.setProductId(product.getId());
            response.setRating(review.getRating());
            response.setComment(review.getComment());
            response.setReviewDate(review.getReviewDate());

            responses.add(response);
        }

        return responses;
    }
 // ==========================
 // Update Review
 // ==========================

 public ReviewResponse updateReview(
         Long reviewId,
         ReviewRequest request) {

     Authentication authentication =
             SecurityContextHolder.getContext().getAuthentication();

     String email = authentication.getName();

     User user = userRepository.findByEmail(email)
             .orElseThrow();

     Review review =
             reviewRepository.findById(reviewId)
                     .orElseThrow(() ->
                             new ReviewNotFoundException(
                                     "Review not found"));

     if (!review.getUser().getId().equals(user.getId())) {

         throw new ReviewNotFoundException(
                 "You can update only your own review.");
     }

     review.setRating(request.getRating());
     review.setComment(request.getComment());

     review = reviewRepository.save(review);

     ReviewResponse response =
             new ReviewResponse();

     response.setReviewId(review.getId());
     response.setUserName(
             user.getFirstName() + " " + user.getLastName());
     response.setProductId(review.getProduct().getId());
     response.setRating(review.getRating());
     response.setComment(review.getComment());
     response.setReviewDate(review.getReviewDate());
     response.setMessage("Review updated successfully.");

     return response;
 }
  // ==========================
  // Delete Review
  // ==========================

  public void deleteReview(Long reviewId) {

      Authentication authentication =
              SecurityContextHolder.getContext().getAuthentication();

      String email = authentication.getName();

      User user = userRepository.findByEmail(email)
              .orElseThrow();

      Review review =
              reviewRepository.findById(reviewId)
                      .orElseThrow(() ->
                              new ReviewNotFoundException(
                                      "Review not found"));

      if (!review.getUser().getId().equals(user.getId())) {

          throw new ReviewNotFoundException(
                  "You can delete only your own review.");
      }

      reviewRepository.delete(review);
  }
 }