package com.nivedita.ecommerce.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import com.nivedita.ecommerce.dto.request.CartRequest;
import com.nivedita.ecommerce.dto.response.CartResponse;
import com.nivedita.ecommerce.service.CartService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/cart")
@Validated
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @PostMapping("/add")
    @PreAuthorize("hasRole('USER')")
    public CartResponse addToCart(
            @Valid @RequestBody CartRequest request) {

        return cartService.addToCart(request);
    }

    @GetMapping
    @PreAuthorize("hasRole('USER')")
    public CartResponse getCart() {

        return cartService.getCart();
    }
    

    @PutMapping("/update")
    @PreAuthorize("hasRole('USER')")
    public CartResponse updateCartItem(
            @Valid @RequestBody CartRequest request) {

        return cartService.updateCartItem(request);
    }

    @DeleteMapping("/{productId}")
    @PreAuthorize("hasRole('USER')")
    public String deleteCartItem(
            @PathVariable Long productId) {

        cartService.deleteCartItem(productId);

        return "Product removed from cart successfully.";
    }
}