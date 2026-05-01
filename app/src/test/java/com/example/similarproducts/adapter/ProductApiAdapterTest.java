package com.example.similarproducts.adapter;

import com.example.similarproducts.exception.ProductNotFoundException;
import com.example.similarproducts.model.ProductDetail;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
class ProductApiAdapterTest {

    static MockWebServer mockWebServer;

    @Autowired
    ProductApiAdapter adapter;

    @BeforeAll
    static void setUp() throws IOException {
        mockWebServer = new MockWebServer();
        mockWebServer.start();
    }

    @AfterAll
    static void tearDown() throws IOException {
        mockWebServer.shutdown();
    }

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) {
        registry.add("products.api.base-url", () -> "http://localhost:" + mockWebServer.getPort());
    }

    @Test
    void findSimilarIds_returnsIds() {
        mockWebServer.enqueue(jsonResponse("[2,3,4]"));

        List<Integer> ids = adapter.findSimilarIds("1");

        assertThat(ids).containsExactly(2, 3, 4);
    }

    @Test
    void findSimilarIds_throwsNotFoundWhenProductDoesNotExist() {
        mockWebServer.enqueue(new MockResponse().setResponseCode(404));

        assertThatThrownBy(() -> adapter.findSimilarIds("999"))
                .isInstanceOf(ProductNotFoundException.class);
    }

    @Test
    void findById_returnsProduct() {
        mockWebServer.enqueue(jsonResponse("{\"id\":\"1\",\"name\":\"Shirt\",\"price\":9.99,\"availability\":true}"));

        Optional<ProductDetail> result = adapter.findById("1");

        assertThat(result).isPresent();
        assertThat(result.get().name()).isEqualTo("Shirt");
    }

    @Test
    void findById_returnsEmptyOnError() {
        mockWebServer.enqueue(new MockResponse().setResponseCode(500));

        Optional<ProductDetail> result = adapter.findById("6");

        assertThat(result).isEmpty();
    }

    @Test
    void findById_returnsEmptyOnTimeout() {
        mockWebServer.enqueue(new MockResponse()
                .setBody("{\"id\":\"1000\",\"name\":\"Coat\",\"price\":89.99,\"availability\":true}")
                .addHeader("Content-Type", "application/json")
                .setBodyDelay(5, TimeUnit.SECONDS));

        Optional<ProductDetail> result = adapter.findById("1000");

        assertThat(result).isEmpty();
    }

    private MockResponse jsonResponse(String body) {
        return new MockResponse()
                .setBody(body)
                .addHeader("Content-Type", "application/json");
    }
}
