package com.example.order_service.client;

import com.example.order_service.dto.ProductResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class ProductClient {

    private final RestClient restClient;

    public ProductClient(
            RestClient.Builder builder,
            @Value("${services.product.url:http://localhost:8081}") String url
    ) {
        this.restClient = builder
                .baseUrl(url)
                .build();
    }

    public ProductResponse getById(Long id) {
        return restClient.get()
                .uri("/api/menu-items/{id}", id)
                .retrieve()
                .body(ProductResponse.class);
    }
}
