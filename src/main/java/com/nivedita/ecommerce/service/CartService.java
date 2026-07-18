package com.nivedita.ecommerce.service;

import java.util.Optional;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.nivedita.ecommerce.dto.request.CartRequest;
import com.nivedita.ecommerce.dto.response.CartItemResponse;
import com.nivedita.ecommerce.dto.response.CartResponse;
import com.nivedita.ecommerce.entity.Cart;
import com.nivedita.ecommerce.entity.CartItem;
import com.nivedita.ecommerce.entity.Product;
import com.nivedita.ecommerce.entity.User;
import com.nivedita.ecommerce.exception.CartItemNotFoundException;
import com.nivedita.ecommerce.exception.ProductNotFoundException;
import com.nivedita.ecommerce.repository.CartItemRepository;
import com.nivedita.ecommerce.repository.CartRepository;
import com.nivedita.ecommerce.repository.ProductRepository;
import com.nivedita.ecommerce.repository.UserRepository;

@Service
public class CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public CartService(
            CartRepository cartRepository,
            CartItemRepository cartItemRepository,
            ProductRepository productRepository,
            UserRepository userRepository) {

        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
    }
    
    public CartResponse addToCart(CartRequest request) {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();
        System.out.println("Authentication = " + authentication);
        System.out.println("Principal = " + authentication.getPrincipal());
        System.out.println("Authorities = " + authentication.getAuthorities());

        String email = authentication.getName();

        User user =
                userRepository.findByEmail(email)
                        .orElseThrow();

        Cart cart =
                cartRepository.findByUser(user)
                        .orElseGet(() -> {

                            Cart newCart = new Cart();
                            newCart.setUser(user);

                            return cartRepository.save(newCart);
                        });

        Product product =
                productRepository.findById(request.getProductId())
                .orElseThrow(() ->
                new CartItemNotFoundException("Product not found in cart"));

        Optional<CartItem> existingCartItem =
                cartItemRepository.findByCartAndProduct(
                        cart,
                        product);

        

        CartItem savedCartItem;

        if (existingCartItem.isPresent()) {

            CartItem cartItem = existingCartItem.get();

            cartItem.setQuantity(
                    cartItem.getQuantity() + request.getQuantity());

            savedCartItem = cartItemRepository.save(cartItem);

        } else {

            CartItem cartItem = new CartItem();

            cartItem.setCart(cart);
            cartItem.setProduct(product);
            cartItem.setQuantity(request.getQuantity());

            savedCartItem = cartItemRepository.save(cartItem);
        }

        
        CartResponse response = new CartResponse();

        response.setCartId(cart.getId());
        response.setMessage("Product added to cart successfully.");

        return response;
    }
        
        public CartResponse getCart() {

            Authentication authentication =
                    SecurityContextHolder.getContext().getAuthentication();

            String email = authentication.getName();

            User user =
                    userRepository.findByEmail(email)
                            .orElseThrow();

            Cart cart =
                    cartRepository.findByUser(user)
                            .orElseThrow();

            List<CartItem> cartItems =
                    cartItemRepository.findByCart(cart);

            List<CartItemResponse> itemResponses =
                    new ArrayList<>();

            BigDecimal grandTotal = BigDecimal.ZERO;

            for (CartItem cartItem : cartItems) {

                CartItemResponse itemResponse =
                        new CartItemResponse();

                itemResponse.setProductId(
                        cartItem.getProduct().getId());

                itemResponse.setProductName(
                        cartItem.getProduct().getName());

                itemResponse.setPrice(
                        cartItem.getProduct().getPrice());

                itemResponse.setQuantity(
                        cartItem.getQuantity());

                BigDecimal totalPrice =
                        cartItem.getProduct()
                                .getPrice()
                                .multiply(
                                        BigDecimal.valueOf(
                                                cartItem.getQuantity()));

                itemResponse.setTotalPrice(totalPrice);

                grandTotal = grandTotal.add(totalPrice);

                itemResponses.add(itemResponse);
            }

            CartResponse response =
                    new CartResponse();

            response.setCartId(cart.getId());
            response.setItems(itemResponses);
            response.setGrandTotal(grandTotal);
            response.setMessage("Cart fetched successfully.");

            return response;
        
        }
    
        public CartResponse updateCartItem(CartRequest request) {

            Authentication authentication =
                    SecurityContextHolder.getContext().getAuthentication();

            String email = authentication.getName();

            User user = userRepository.findByEmail(email)
                    .orElseThrow();

            Cart cart = cartRepository.findByUser(user)
                    .orElseThrow();

            Product product =
                    productRepository.findById(request.getProductId())
                    .orElseThrow(() ->
                            new ProductNotFoundException("Product not found"));
            CartItem cartItem =
                    cartItemRepository.findByCartAndProduct(cart, product)
                    .orElseThrow(() ->
                    new CartItemNotFoundException("Product not found in cart"));

            cartItem.setQuantity(request.getQuantity());

            cartItemRepository.save(cartItem);

            return getCart();
        }
        public void deleteCartItem(Long productId) {

            Authentication authentication =
                    SecurityContextHolder.getContext().getAuthentication();

            String email = authentication.getName();

            User user = userRepository.findByEmail(email)
                    .orElseThrow();

            Cart cart = cartRepository.findByUser(user)
                    .orElseThrow();

            Product product =
                    productRepository.findById(productId)
                            .orElseThrow(() ->
                                    new ProductNotFoundException("Product not found"));

            CartItem cartItem =
                    cartItemRepository.findByCartAndProduct(cart, product)
                            .orElseThrow(() ->
                                    new RuntimeException("Product not found in cart"));

            cartItemRepository.delete(cartItem);
        }
}