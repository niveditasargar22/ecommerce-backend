package com.nivedita.ecommerce.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.nivedita.ecommerce.entity.Product;
import com.nivedita.ecommerce.entity.Review;
import com.nivedita.ecommerce.entity.User;

public interface ReviewRepository
        extends JpaRepository<Review, Long> {

    List<Review> findByProduct(Product product);

    Optional<Review> findByUserAndProduct(
            User user,
            Product product);
}