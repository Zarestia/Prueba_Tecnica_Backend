package com.example.similarproducts.port;

import com.example.similarproducts.model.ProductDetail;

import java.util.List;
import java.util.Optional;

// Interface that defines the contract for a product repository, which includes methods for finding similar product IDs and retrieving product details by ID.
public interface ProductRepository {
    List<Integer> findSimilarIds(String productId);
    Optional<ProductDetail> findById(String productId);
}
