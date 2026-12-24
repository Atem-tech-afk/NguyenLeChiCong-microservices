package com.example.order_service.controller;

import com.example.order_service.dto.OrderInventoryMessage;
import com.example.order_service.dto.OrderRequest;
import com.example.order_service.dto.OrderResponse;
import com.example.order_service.dto.ProductResponse;
import com.example.order_service.messaging.OrderInventoryProducer;
import com.example.order_service.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

/**
 * REST Controller cung cấp các API quản lý đơn hàng và tích hợp liên service trong order-service.
 */
@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;
    private final OrderInventoryProducer orderInventoryProducer;
    private final RestClient menuClient;
    private final RestClient customerClient;
    private final RestClient preparationClient;
    private final RestClient paymentClient;

    /**
     * Khởi tạo {@link OrderController} với các service, producer và RestClient phụ thuộc.
     *
     * @param orderService service xử lý nghiệp vụ đơn hàng
     * @param orderInventoryProducer producer gửi message trừ tồn kho qua RabbitMQ
     * @param builder đối tượng tạo RestClient
     * @param productUrl URL của product-service
     * @param customerUrl URL của customer-service
     * @param preparationUrl URL của preparation-service
     * @param paymentUrl URL của payment-service
     */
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

    /**
     * Lấy danh sách toàn bộ đơn hàng.
     *
     * @return danh sách thông tin đơn hàng
     */
    @GetMapping
    public List<OrderResponse> getAll() {
        return orderService.getAll();
    }

    /**
     * Tìm kiếm, lọc theo trạng thái và phân trang danh sách đơn hàng.
     *
     * @param keyword từ khóa tìm kiếm theo mã đơn, tên hoặc số điện thoại khách hàng
     * @param status trạng thái đơn hàng cần lọc
     * @param page chỉ số trang (bắt đầu từ 0)
     * @param size số phần tử mỗi trang
     * @param sortBy trường sắp xếp
     * @param sortDir chiều sắp xếp ({@code asc} hoặc {@code desc})
     * @return trang kết quả đơn hàng phù hợp
     */
    @GetMapping("/search")
    public Page<OrderResponse> search(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir
    ) {
        Sort sort = "asc".equalsIgnoreCase(sortDir)
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();
        return orderService.search(keyword, status, PageRequest.of(page, size, sort));
    }

    /**
     * Lấy thông tin chi tiết đơn hàng theo ID.
     *
     * @param id mã định danh đơn hàng
     * @return thông tin đơn hàng
     */
    @GetMapping("/{id}")
    public ResponseEntity<OrderResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(orderService.getById(id));
    }

    /**
     * Tra cứu đơn hàng theo mã đơn hàng.
     *
     * @param orderCode mã đơn hàng
     * @return thông tin đơn hàng
     */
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

    /**
     * Lấy trạng thái hiện tại của đơn hàng theo ID.
     *
     * @param id mã định danh đơn hàng
     * @return bản đồ chứa ID, mã đơn và trạng thái đơn hàng
     */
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

    /**
     * Cập nhật trạng thái của đơn hàng theo ID.
     *
     * @param id mã định danh đơn hàng
     * @param payload dữ liệu JSON chứa trường {@code status}
     * @return thông tin đơn hàng sau khi cập nhật hoặc 400 nếu trạng thái rỗng
     */
    @RequestMapping(value = "/{id}/status", method = {RequestMethod.PATCH, RequestMethod.PUT})
    public ResponseEntity<OrderResponse> updateStatus(@PathVariable Long id, @RequestBody Map<String, String> payload) {
        String status = payload.get("status");
        if (status == null || status.isBlank()) {
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.ok(orderService.updateStatus(id, status));
    }

    /**
     * Xóa đơn hàng theo ID.
     *
     * @param id mã định danh đơn hàng
     * @return phản hồi không có nội dung (204 No Content)
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        orderService.delete(id);
        return ResponseEntity.noContent().build();
    }

    // ==========================================
    // Inter-Service Communication (Lab 01 & Lab 03)
    // ==========================================

    /**
     * Lấy thông tin sản phẩm từ product-service theo ID.
     *
     * @param id mã định danh sản phẩm
     * @return thông tin sản phẩm
     */
    @GetMapping("/product/{id}")
    public ResponseEntity<ProductResponse> getProductFromMenuService(@PathVariable Long id) {
        return ResponseEntity.ok(orderService.getProduct(id));
    }

    /**
     * Tra cứu thông tin khách hàng từ customer-service theo số điện thoại.
     *
     * @param phone số điện thoại khách hàng
     * @return chuỗi JSON thông tin khách hàng từ customer-service
     */
    @GetMapping("/customer-by-phone/{phone}")
    public ResponseEntity<String> getCustomerFromCustomerService(@PathVariable String phone) {
        String result = customerClient.get()
                .uri("/api/customers/phone/{phone}", phone)
                .retrieve()
                .body(String.class);
        return ResponseEntity.ok(result);
    }

    /**
     * Gửi đơn hàng sang preparation-service để tạo phiếu pha chế và cập nhật trạng thái đơn.
     *
     * @param id mã định danh đơn hàng
     * @return phản hồi từ preparation-service
     */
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

    /**
     * Gửi yêu cầu thanh toán đơn hàng sang payment-service và cập nhật trạng thái đơn thành {@code PAID}.
     *
     * @param id mã định danh đơn hàng
     * @param payload dữ liệu JSON chứa phương thức thanh toán {@code method}
     * @return phản hồi từ payment-service
     */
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
     * Hủy đơn hàng:
     * 1. Kiểm tra trạng thái đơn và gọi RestClient sang payment-service để đảm bảo đơn chưa thanh toán thành công.
     * 2. Gọi RestClient sang preparation-service để hủy phiếu pha chế (nếu có và chưa hoàn tất).
     * 3. Cập nhật trạng thái đơn thành CANCELLED và gửi message RabbitMQ sang inventory-service để hoàn tồn kho.
     *
     * @param id mã định danh đơn hàng
     * @return thông tin đơn hàng sau khi hủy
     */
    @PostMapping("/{id}/cancel")
    public ResponseEntity<?> cancelOrder(@PathVariable Long id) {
        OrderResponse order = orderService.getById(id);
        if ("CANCELLED".equalsIgnoreCase(order.status())) {
            return ResponseEntity.badRequest().body(Map.of("message", "Đơn hàng đã được hủy trước đó"));
        }
        if ("PAID".equalsIgnoreCase(order.status())) {
            return ResponseEntity.badRequest().body(Map.of("message", "Không thể hủy đơn hàng đã thanh toán"));
        }

        List<Map<String, Object>> payments = paymentClient.get()
                .uri("/api/payments/order/{orderId}", id)
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});
        boolean hasSuccessPayment = payments != null && payments.stream()
                .anyMatch(p -> "SUCCESS".equalsIgnoreCase(String.valueOf(p.get("status"))));
        if (hasSuccessPayment) {
            return ResponseEntity.badRequest().body(Map.of("message", "Đơn hàng đã có giao dịch thanh toán thành công, vui lòng hoàn tiền trước"));
        }

        try {
            Map<String, Object> ticket = preparationClient.get()
                    .uri("/api/preparations/order/{orderId}", id)
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {});
            if (ticket != null && ticket.get("id") != null) {
                String ticketStatus = String.valueOf(ticket.get("status"));
                if ("COMPLETED".equalsIgnoreCase(ticketStatus)) {
                    return ResponseEntity.badRequest().body(Map.of("message", "Không thể hủy đơn hàng đã pha chế hoàn tất"));
                }
                if (!"CANCELLED".equalsIgnoreCase(ticketStatus)) {
                    preparationClient.put()
                            .uri("/api/preparations/{ticketId}/status", ticket.get("id"))
                            .body(Map.of("status", "CANCELLED"))
                            .retrieve()
                            .toBodilessEntity();
                }
            }
        } catch (HttpClientErrorException.NotFound ignored) {
            // Đơn hàng chưa được gửi sang preparation-service -> tiếp tục hủy bình thường
        }

        OrderResponse cancelled = orderService.cancelOrder(id);
        return ResponseEntity.ok(cancelled);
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
