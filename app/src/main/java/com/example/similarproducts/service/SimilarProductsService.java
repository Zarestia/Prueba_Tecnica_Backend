package com.example.similarproducts.service;

import com.example.similarproducts.exception.ProductNotFoundException;
import com.example.similarproducts.model.ProductDetail;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Optional;

@Service
public class SimilarProductsService {

    private final RestClient restClient;
    private final CircuitBreaker circuitBreaker;

    public SimilarProductsService(RestClient restClient, CircuitBreakerRegistry registry) {
        this.restClient = restClient;
        this.circuitBreaker = registry.circuitBreaker("products-api");
    }

    public List<ProductDetail> getSimilarProducts(String productId) {
        List<Integer> ids;
        try {
            ids = circuitBreaker.executeSupplier(() ->
                    restClient.get()
                            .uri("/product/{id}/similarids", productId)
                            .retrieve()
                            .body(new ParameterizedTypeReference<>() {}));
        } catch (HttpClientErrorException.NotFound e) {
            throw new ProductNotFoundException(productId);
        }

        return ids.parallelStream()
                .map(id -> fetchProductDetail(String.valueOf(id)))
                .flatMap(Optional::stream)
                .toList();
    }

    private Optional<ProductDetail> fetchProductDetail(String productId) {
        try {
            return Optional.ofNullable(restClient.get()
                    .uri("/product/{id}", productId)
                    .retrieve()
                    .body(ProductDetail.class));
        } catch (Exception e) {
            return Optional.empty();
        }
    }
}

