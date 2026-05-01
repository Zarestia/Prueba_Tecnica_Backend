package com.example.similarproducts.model;

import java.math.BigDecimal;

// Record class that represents the details of a product, including its ID, name, price, and availability status.
public record ProductDetail(String id, String name, BigDecimal price, Boolean availability) {
}
