package com.example.similarproducts.exception;

// Custom exception class that is thrown when a product with a given ID is not found in the external product service.
public class ProductNotFoundException extends RuntimeException {

    public ProductNotFoundException(String productId) {
        super("Product not found: " + productId);
    }
}
