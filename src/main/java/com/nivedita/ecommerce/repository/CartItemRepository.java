package com.nivedita.ecommerce.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.nivedita.ecommerce.entity.Cart;
import com.nivedita.ecommerce.entity.CartItem;
import com.nivedita.ecommerce.entity.Product;

public interface CartItemRepository
extends JpaRepository<CartItem, Long> {

Optional<CartItem> findByCartAndProduct(
    Cart cart,
    Product product);

List<CartItem> findByCart(Cart cart);
}