package com.example.similarproducts.adapter;

import com.example.similarproducts.exception.ProductNotFoundException;
import com.example.similarproducts.model.ProductDetail;
import com.example.similarproducts.port.ProductRepository;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Optional;

// Adapter class that implements the ProductRepository interface and uses RestClient to make API calls to the external product service.
@Component
public class ProductApiAdapter implements ProductRepository {

    private final RestClient restClient;

    public ProductApiAdapter(RestClient restClient) {
        this.restClient = restClient;
    }

    @Override
    public List<Integer> findSimilarIds(String productId) {
        try {
            return restClient.get()
                    .uri("/product/{id}/similarids", productId)
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {});
        } catch (HttpClientErrorException.NotFound e) {
            throw new ProductNotFoundException(productId);
        }
    }

    @Override
    public Optional<ProductDetail> findById(String productId) {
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
