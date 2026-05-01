package com.example.similarproducts.service;

import com.example.similarproducts.model.ProductDetail;
import com.example.similarproducts.port.ProductRepository;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

// Service class that contains the business logic for retrieving similar products. 
// It interacts with the ProductRepository to fetch similar product IDs and their details, 
// and it uses a CircuitBreaker to handle potential failures when calling the external product service.
@Service
public class SimilarProductsService {

    private final ProductRepository productRepository;
    private final CircuitBreaker circuitBreaker;

    public SimilarProductsService(ProductRepository productRepository, CircuitBreakerRegistry registry) {
        this.productRepository = productRepository;
        this.circuitBreaker = registry.circuitBreaker("products-api");
    }

    public List<ProductDetail> getSimilarProducts(String productId) {
        List<Integer> ids = circuitBreaker.executeSupplier(() -> productRepository.findSimilarIds(productId));
        // List<Integer> ids = productRepository.findSimilarIds(productId);

        return ids.parallelStream()
                .map(id -> productRepository.findById(String.valueOf(id)))
                .flatMap(Optional::stream)
                .toList();
    }
}

