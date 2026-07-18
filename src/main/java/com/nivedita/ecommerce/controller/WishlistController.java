package com.nivedita.ecommerce.controller;

import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.nivedita.ecommerce.dto.response.WishlistResponse;
import com.nivedita.ecommerce.service.WishlistService;

@RestController
@RequestMapping("/api/v1/wishlist")
public class WishlistController {

    private final WishlistService wishlistService;

    public WishlistController(WishlistService wishlistService) {
        this.wishlistService = wishlistService;
    }

    @PostMapping("/{productId}")
    @PreAuthorize("hasRole('USER')")
    public WishlistResponse addToWishlist(
            @PathVariable Long productId) {

        return wishlistService.addToWishlist(productId);
    }

    @GetMapping
    @PreAuthorize("hasRole('USER')")
    public List<WishlistResponse> getWishlist() {

        return wishlistService.getWishlist();
    }

    @DeleteMapping("/{productId}")
    @PreAuthorize("hasRole('USER')")
    public String removeFromWishlist(
            @PathVariable Long productId) {

        wishlistService.removeFromWishlist(productId);

        return "Product removed from wishlist successfully.";
    }
}