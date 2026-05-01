package com.example.similarproducts.service;

import com.example.similarproducts.exception.ProductNotFoundException;
import com.example.similarproducts.model.ProductDetail;
import com.example.similarproducts.port.ProductRepository;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class SimilarProductsServiceTest {

    private final ProductRepository productRepository = mock(ProductRepository.class);
    private final SimilarProductsService service = new SimilarProductsService(
            productRepository, CircuitBreakerRegistry.ofDefaults());

    @Test
    void returnsProductDetails() {
        when(productRepository.findSimilarIds("1")).thenReturn(List.of(2, 3));
        when(productRepository.findById("2")).thenReturn(Optional.of(
                new ProductDetail("2", "Dress", new BigDecimal("19.99"), true)));
        when(productRepository.findById("3")).thenReturn(Optional.of(
                new ProductDetail("3", "Blazer", new BigDecimal("29.99"), false)));

        List<ProductDetail> result = service.getSimilarProducts("1");

        assertThat(result).hasSize(2);
    }

    @Test
    void propagatesNotFoundWhenProductDoesNotExist() {
        when(productRepository.findSimilarIds("999"))
                .thenThrow(new ProductNotFoundException("999"));

        assertThatThrownBy(() -> service.getSimilarProducts("999"))
                .isInstanceOf(ProductNotFoundException.class);
    }

    @Test
    void skipsUnavailableProducts() {
        when(productRepository.findSimilarIds("5")).thenReturn(List.of(1, 6));
        when(productRepository.findById("1")).thenReturn(Optional.of(
                new ProductDetail("1", "Shirt", new BigDecimal("9.99"), true)));
        when(productRepository.findById("6")).thenReturn(Optional.empty());

        List<ProductDetail> result = service.getSimilarProducts("5");

        assertThat(result).hasSize(1);
    }
}

