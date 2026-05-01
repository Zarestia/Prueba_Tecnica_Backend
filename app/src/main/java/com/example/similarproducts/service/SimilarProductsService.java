package com.example.similarproducts.service;

import com.example.similarproducts.model.ProductDetail;
import com.example.similarproducts.port.ProductRepository;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

// Service class that contains the business logic for retrieving similar products. 
// It interacts with the ProductRepository to fetch similar product IDs and their details, 
// and it uses a CircuitBreaker to handle potential failures when calling the external product service.
@Service
public class SimilarProductsService {

    private static final ExecutorService VIRTUAL_EXECUTOR = Executors.newVirtualThreadPerTaskExecutor();

    private final ProductRepository productRepository;
    private final CircuitBreaker circuitBreaker;

    public SimilarProductsService(ProductRepository productRepository, CircuitBreakerRegistry registry) {
        this.productRepository = productRepository;
        this.circuitBreaker = registry.circuitBreaker("products-api");
    }

    public List<ProductDetail> getSimilarProducts(String productId) {
        List<Integer> ids = circuitBreaker.executeSupplier(() -> productRepository.findSimilarIds(productId));

        // Use CompletableFuture to fetch product details in parallel for better performance
        List<CompletableFuture<Optional<ProductDetail>>> futures = ids.stream()
                .map(id -> CompletableFuture.supplyAsync(
                        () -> productRepository.findById(String.valueOf(id)), VIRTUAL_EXECUTOR))
                .toList();

        // Wait for all futures to complete and collect the results, filtering out any that are not present
        return futures.stream()
                .map(CompletableFuture::join)
                .flatMap(Optional::stream)
                .toList();
    }
}

