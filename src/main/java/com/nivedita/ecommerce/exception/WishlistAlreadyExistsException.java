package com.nivedita.ecommerce.exception;

public class WishlistAlreadyExistsException extends RuntimeException {

    public WishlistAlreadyExistsException(String message) {
        super(message);
    }
}