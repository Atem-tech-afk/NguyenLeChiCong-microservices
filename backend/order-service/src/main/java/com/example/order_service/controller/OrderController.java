package com.example.order_service.controller;

import com.example.order_service.dto.OrderInventoryMessage;
import com.example.order_service.dto.OrderRequest;
import com.example.order_service.dto.OrderResponse;
import com.example.order_service.dto.ProductResponse;
import com.example.order_service.messaging.OrderInventoryProducer;
import com.example.order_service.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;
    private final OrderInventoryProducer orderInventoryProducer;
    private final RestClient menuClient;
    private final RestClient customerClient;
    private final RestClient preparationClient;
    private final RestClient paymentClient;

    public OrderController(
            OrderService orderService,
            OrderInventoryProducer orderInventoryProducer,
            RestClient.Builder builder,
            @Value("${services.product.url:http://localhost:8081}") String productUrl,
            @Value("${services.customer.url:http://localhost:8083}") String customerUrl,
            @Value("${services.preparation.url:http://localhost:8085}") String preparationUrl,
            @Value("${services.payment.url:http://localhost:8086}") String paymentUrl
    ) {
        this.orderService = orderService;
        this.orderInventoryProducer = orderInventoryProducer;
        this.menuClient = builder.baseUrl(productUrl).build();
        this.customerClient = builder.baseUrl(customerUrl).build();
        this.preparationClient = builder.baseUrl(preparationUrl).build();
        this.paymentClient = builder.baseUrl(paymentUrl).build();
    }

    @GetMapping
    public List<OrderResponse> getAll() {
        return orderService.getAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(orderService.getById(id));
    }

    @GetMapping("/code/{orderCode}")
    public ResponseEntity<OrderResponse> getByOrderCode(@PathVariable String orderCode) {
        return ResponseEntity.ok(orderService.getByOrderCode(orderCode));
    }

    /**
     * API Tạo đơn hàng chuẩn Lab 03: tiếp nhận DTO và validate
     */
    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(@Valid @RequestBody OrderRequest request) {
        OrderResponse saved = orderService.createOrder(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @GetMapping("/{id}/status")
    public ResponseEntity<Map<String, Object>> getStatus(@PathVariable Long id) {
        OrderResponse order = orderService.getById(id);
        Map<String, Object> res = Map.of(
                "id", order.id(),
                "orderCode", order.orderCode(),
                "status", order.status()
        );
        return ResponseEntity.ok(res);
    }

    @RequestMapping(value = "/{id}/status", method = {RequestMethod.PATCH, RequestMethod.PUT})
    public ResponseEntity<OrderResponse> updateStatus(@PathVariable Long id, @RequestBody Map<String, String> payload) {
        String status = payload.get("status");
        if (status == null || status.isBlank()) {
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.ok(orderService.updateStatus(id, status));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        orderService.delete(id);
        return ResponseEntity.noContent().build();
    }

    // ==========================================
    // Inter-Service Communication (Lab 01 & Lab 03)
    // ==========================================

    @GetMapping("/product/{id}")
    public ResponseEntity<ProductResponse> getProductFromMenuService(@PathVariable Long id) {
        return ResponseEntity.ok(orderService.getProduct(id));
    }

    @GetMapping("/customer-by-phone/{phone}")
    public ResponseEntity<String> getCustomerFromCustomerService(@PathVariable String phone) {
        String result = customerClient.get()
                .uri("/api/customers/phone/{phone}", phone)
                .retrieve()
                .body(String.class);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/{id}/send-to-preparation")
    public ResponseEntity<String> sendToPreparation(@PathVariable Long id) {
        OrderResponse order = orderService.getById(id);
        StringBuilder summary = new StringBuilder();
        if (order.items() != null) {
            for (var item : order.items()) {
                summary.append(item.quantity()).append("x ").append(item.itemName()).append("; ");
            }
        }
        Map<String, Object> ticketPayload = Map.of(
                "orderId", order.id(),
                "orderCode", order.orderCode(),
                "itemsSummary", summary.toString(),
                "status", "WAITING",
                "note", "Khách: " + order.customerName()
        );

        String result = preparationClient.post()
                .uri("/api/preparations")
                .body(ticketPayload)
                .retrieve()
                .body(String.class);

        orderService.updateStatus(id, "BREWING_QUEUED");
        return ResponseEntity.ok(result);
    }

    @PostMapping("/{id}/pay")
    public ResponseEntity<String> processPayment(@PathVariable Long id, @RequestBody Map<String, String> payload) {
        OrderResponse order = orderService.getById(id);
        String method = payload.getOrDefault("method", "CASH");
        Map<String, Object> paymentPayload = Map.of(
                "orderId", order.id(),
                "orderCode", order.orderCode(),
                "amount", order.totalAmount(),
                "paymentMethod", method,
                "status", "SUCCESS"
        );

        String result = paymentClient.post()
                .uri("/api/payments/pay")
                .body(paymentPayload)
                .retrieve()
                .body(String.class);

        orderService.updateStatus(id, "PAID");
        return ResponseEntity.ok(result);
    }

    /**
     * Endpoint phục vụ kiểm thử gửi OrderInventoryMessage (kể cả dữ liệu hợp lệ hoặc không hợp lệ)
     * qua RabbitMQ tới inventory-service (Lab 04 - Câu D).
     */
    @PostMapping("/inventory-test")
    public ResponseEntity<String> sendInventoryTestMessage(@RequestBody OrderInventoryMessage message) {
        orderInventoryProducer.sendInventoryDeductMessage(message);
        return ResponseEntity.ok("Đã gửi message xử lý tồn kho qua RabbitMQ");
    }
}
