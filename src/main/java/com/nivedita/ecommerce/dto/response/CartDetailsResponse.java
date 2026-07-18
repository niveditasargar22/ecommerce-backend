package com.nivedita.ecommerce.dto.response;

import java.math.BigDecimal;
import java.util.List;

public class CartDetailsResponse {

    private Long cartId;

    private List<CartItemResponse> items;

    private BigDecimal grandTotal;

    public CartDetailsResponse() {
    }

    public Long getCartId() {
        return cartId;
    }

    public void setCartId(Long cartId) {
        this.cartId = cartId;
    }

    public List<CartItemResponse> getItems() {
        return items;
    }

    public void setItems(List<CartItemResponse> items) {
        this.items = items;
    }

    public BigDecimal getGrandTotal() {
        return grandTotal;
    }

    public void setGrandTotal(BigDecimal grandTotal) {
        this.grandTotal = grandTotal;
    }
}