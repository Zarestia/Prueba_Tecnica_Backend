package com.example.similarproducts.controller;

import com.example.similarproducts.exception.ProductNotFoundException;
import com.example.similarproducts.model.ProductDetail;
import com.example.similarproducts.service.SimilarProductsService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

// REST controller that handles HTTP requests for retrieving similar products based on a given product ID. 
// It uses the SimilarProductsService to fetch the data and returns appropriate HTTP responses.
@RestController
public class SimilarProductsController {

    private final SimilarProductsService similarProductsService;

    public SimilarProductsController(SimilarProductsService similarProductsService) {
        this.similarProductsService = similarProductsService;
    }

    @GetMapping("/product/{productId}/similar")
    public ResponseEntity<List<ProductDetail>> getSimilarProducts(@PathVariable String productId) {
        try {
            return ResponseEntity.ok(similarProductsService.getSimilarProducts(productId));
        } catch (ProductNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }
}

