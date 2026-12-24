package com.example.order_service.client;

import com.example.order_service.dto.ProductResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/**
 * Client gọi API sang product-service (menu-service) để lấy thông tin món.
 */
@Component
public class ProductClient {

    private final RestClient restClient;

    /**
     * Khởi tạo {@link ProductClient} với địa chỉ URL của product-service.
     *
     * @param builder đối tượng tạo RestClient
     * @param url địa chỉ gốc của product-service
     */
    public ProductClient(
            RestClient.Builder builder,
            @Value("${services.product.url:http://localhost:8081}") String url
    ) {
        this.restClient = builder
                .baseUrl(url)
                .build();
    }

    /**
     * Lấy thông tin sản phẩm theo mã ID từ product-service.
     *
     * @param id mã định danh sản phẩm
     * @return thông tin sản phẩm tương ứng
     */
    public ProductResponse getById(Long id) {
        return restClient.get()
                .uri("/api/menu-items/{id}", id)
                .retrieve()
                .body(ProductResponse.class);
    }
}
