package com.nivedita.ecommerce.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.nivedita.ecommerce.dto.response.WishlistResponse;
import com.nivedita.ecommerce.entity.Product;
import com.nivedita.ecommerce.entity.User;
import com.nivedita.ecommerce.entity.Wishlist;
import com.nivedita.ecommerce.exception.ProductNotFoundException;
import com.nivedita.ecommerce.exception.WishlistAlreadyExistsException;
import com.nivedita.ecommerce.repository.ProductRepository;
import com.nivedita.ecommerce.repository.UserRepository;
import com.nivedita.ecommerce.repository.WishlistRepository;

@Service
public class WishlistService {

    private final WishlistRepository wishlistRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public WishlistService(
            WishlistRepository wishlistRepository,
            ProductRepository productRepository,
            UserRepository userRepository) {

        this.wishlistRepository = wishlistRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
    }

    // Add Wishlist
    public WishlistResponse addToWishlist(Long productId) {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        String email = authentication.getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow();

        Product product = productRepository.findById(productId)
                .orElseThrow(() ->
                        new ProductNotFoundException("Product not found"));

        if (wishlistRepository.findByUserAndProduct(user, product).isPresent()) {
            throw new WishlistAlreadyExistsException(
                    "Product already exists in wishlist.");
        }

        Wishlist wishlist = new Wishlist();

        wishlist.setUser(user);
        wishlist.setProduct(product);

        wishlistRepository.save(wishlist);

        WishlistResponse response = new WishlistResponse();

        response.setProductId(product.getId());
        response.setProductName(product.getName());
        response.setPrice(product.getPrice());
        response.setImageUrl(product.getImageUrl());
        response.setMessage("Product added to wishlist.");

        return response;
    }

    // Get Wishlist
    public List<WishlistResponse> getWishlist() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        String email = authentication.getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow();

        List<Wishlist> wishlistItems =
                wishlistRepository.findByUser(user);

        List<WishlistResponse> responses =
                new ArrayList<>();

        for (Wishlist wishlist : wishlistItems) {

            WishlistResponse response = new WishlistResponse();

            response.setProductId(wishlist.getProduct().getId());
            response.setProductName(wishlist.getProduct().getName());
            response.setPrice(wishlist.getProduct().getPrice());
            response.setImageUrl(wishlist.getProduct().getImageUrl());

            responses.add(response);
        }

        return responses;
    }

    // Remove Wishlist
    public void removeFromWishlist(Long productId) {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        String email = authentication.getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow();

        Product product = productRepository.findById(productId)
                .orElseThrow(() ->
                        new ProductNotFoundException("Product not found"));

        Wishlist wishlist =
                wishlistRepository.findByUserAndProduct(user, product)
                        .orElseThrow(() ->
                                new RuntimeException("Product not found in wishlist."));

        wishlistRepository.delete(wishlist);
    }
}