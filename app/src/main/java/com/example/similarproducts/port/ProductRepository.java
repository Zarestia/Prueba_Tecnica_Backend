package com.example.similarproducts.port;

import com.example.similarproducts.model.ProductDetail;

import java.util.List;
import java.util.Optional;

public interface ProductRepository {
    List<Integer> findSimilarIds(String productId);
    Optional<ProductDetail> findById(String productId);
}
