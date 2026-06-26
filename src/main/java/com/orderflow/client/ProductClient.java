package com.orderflow.client;

import com.orderflow.dto.common.ApiResponse;
import com.orderflow.exception.ResourceNotFoundException;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class ProductClient {

    private final RestClient restClient;

    public ProductClient(RestClient.Builder builder) {

        this.restClient = builder
                .baseUrl("http://localhost:8081")
                .build();
    }

    public ProductResponse getProduct(Long productId) {

        ApiResponse<ProductResponse> result =
                restClient.get()
                        .uri("/api/products/{id}", productId)
                        .retrieve()
                        .onStatus(
                                HttpStatusCode::is4xxClientError,
                                (request, response) -> {
                                    throw new ResourceNotFoundException(
                                            "Product not found with id : " + productId);
                                })
                        .onStatus(
                                HttpStatusCode::is5xxServerError,
                                (request, response) -> {
                                    throw new RuntimeException(
                                            "Product service is unavailable");
                                })
                        .body(new ParameterizedTypeReference<ApiResponse<ProductResponse>>() {});

        return result.getData();
    }
}