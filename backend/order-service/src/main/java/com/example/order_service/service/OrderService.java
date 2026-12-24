package com.example.order_service.service;

import com.example.order_service.client.ProductClient;
import com.example.order_service.dto.*;
import com.example.order_service.entity.Order;
import com.example.order_service.entity.OrderItem;
import com.example.order_service.exception.ResourceNotFoundException;
import com.example.order_service.messaging.OrderInventoryProducer;
import com.example.order_service.repository.OrderRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Service xử lý nghiệp vụ Đơn hàng, gọi đồng bộ menu-service và gửi message RabbitMQ (order-service).
 */
@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductClient productClient;
    private final OrderInventoryProducer orderInventoryProducer;

    public OrderService(
            OrderRepository orderRepository,
            ProductClient productClient,
            OrderInventoryProducer orderInventoryProducer
    ) {
        this.orderRepository = orderRepository;
        this.productClient = productClient;
        this.orderInventoryProducer = orderInventoryProducer;
    }

    /** Chuyển đổi Entity Order và danh sách OrderItem sang DTO OrderResponse. */
    public OrderResponse toResponse(Order order) {
        List<OrderItemResponse> itemResponses = new ArrayList<>();
        if (order.getItems() != null) {
            for (OrderItem item : order.getItems()) {
                itemResponses.add(new OrderItemResponse(
                        item.getId(),
                        item.getMenuItemId(),
                        item.getItemName(),
                        item.getQuantity(),
                        item.getUnitPrice(),
                        item.getSubtotal()
                ));
            }
        }
        return new OrderResponse(
                order.getId(),
                order.getOrderCode(),
                order.getCustomerName(),
                order.getCustomerPhone(),
                order.getOrderDate(),
                order.getStatus(),
                order.getTotalAmount(),
                itemResponses
        );
    }

    /** Lấy toàn bộ danh sách đơn hàng. */
    public List<OrderResponse> getAll() {
        return orderRepository.findAll().stream().map(this::toResponse).toList();
    }

    /** Tìm kiếm đơn hàng theo từ khóa, lọc theo trạng thái và phân trang. */
    public Page<OrderResponse> search(String keyword, String status, Pageable pageable) {
        String normalizedKeyword = (keyword != null && !keyword.isBlank()) ? keyword.trim() : null;
        String normalizedStatus = (status != null && !status.isBlank()) ? status.trim() : null;
        return orderRepository.search(normalizedKeyword, normalizedStatus, pageable)
                .map(this::toResponse);
    }

    /** Lấy chi tiết đơn hàng theo ID. */
    public OrderResponse getById(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đơn hàng với mã ID: " + id));
        return toResponse(order);
    }

    /** Tra cứu đơn hàng theo mã đơn (orderCode). */
    public OrderResponse getByOrderCode(String orderCode) {
        Order order = orderRepository.findByOrderCode(orderCode)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đơn hàng với mã: " + orderCode));
        return toResponse(order);
    }

    /** Gọi sang menu-service qua ProductClient để lấy thông tin sản phẩm theo ID. */
    public ProductResponse getProduct(Long productId) {
        return productClient.getById(productId);
    }

    /**
     * Quy trình tạo đơn hàng chuẩn Lab 03:
     * 1. Tiếp nhận danh sách sản phẩm và số lượng từ Request DTO.
     * 2. Gọi Menu Service thông qua ProductClient để kiểm tra và lấy đơn giá thực tế.
     * 3. Tính thành tiền và tổng tiền.
     * 4. Lưu Order & OrderItems vào CSDL.
     * 5. Trả về kết quả qua OrderResponse DTO.
     */
    @Transactional
    public OrderResponse createOrder(OrderRequest request) {
        Order order = new Order();
        order.setCustomerName(request.customerName());
        order.setCustomerPhone(request.customerPhone());
        order.setOrderDate(LocalDateTime.now());
        order.setStatus("PENDING");
        order.setOrderCode("ORD-" + System.currentTimeMillis());

        BigDecimal totalAmount = BigDecimal.ZERO;
        List<OrderItem> orderItems = new ArrayList<>();

        for (OrderItemRequest itemReq : request.items()) {
            // Gọi Product Service (Menu Service) kiểm tra và lấy giá
            ProductResponse product = productClient.getById(itemReq.menuItemId());

            BigDecimal unitPrice = product.price();
            BigDecimal subtotal = unitPrice.multiply(BigDecimal.valueOf(itemReq.quantity()));
            totalAmount = totalAmount.add(subtotal);

            OrderItem orderItem = new OrderItem(
                    null,
                    product.id(),
                    product.name(),
                    itemReq.quantity(),
                    unitPrice,
                    subtotal,
                    order
            );
            orderItems.add(orderItem);
        }

        order.setItems(orderItems);
        order.setTotalAmount(totalAmount);

        Order saved = orderRepository.save(order);

        // Đóng gói danh sách món và gửi message bất đồng bộ sang inventory-service qua RabbitMQ
        List<OrderInventoryMessage.OrderInventoryItem> inventoryItems = saved.getItems().stream()
                .map(item -> new OrderInventoryMessage.OrderInventoryItem(
                        null,
                        item.getMenuItemId(),
                        item.getItemName(),
                        item.getQuantity()
                ))
                .toList();

        orderInventoryProducer.sendInventoryDeductMessage(new OrderInventoryMessage(
                saved.getId(),
                saved.getOrderCode(),
                inventoryItems
        ));

        return toResponse(saved);
    }

    /** Cập nhật trạng thái đơn hàng theo ID. */
    @Transactional
    public OrderResponse updateStatus(Long id, String status) {
        Order existing = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đơn hàng với mã ID: " + id));
        existing.setStatus(status);
        Order saved = orderRepository.save(existing);
        return toResponse(saved);
    }

    /**
     * Hủy đơn hàng theo ID và gửi message hoàn tồn kho bất đồng bộ sang inventory-service qua RabbitMQ.
     */
    @Transactional
    public OrderResponse cancelOrder(Long id) {
        Order existing = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đơn hàng với mã ID: " + id));
        existing.setStatus("CANCELLED");
        Order saved = orderRepository.save(existing);

        List<OrderInventoryMessage.OrderInventoryItem> inventoryItems = saved.getItems().stream()
                .map(item -> new OrderInventoryMessage.OrderInventoryItem(
                        null,
                        item.getMenuItemId(),
                        item.getItemName(),
                        item.getQuantity()
                ))
                .toList();

        if (!inventoryItems.isEmpty()) {
            orderInventoryProducer.sendInventoryRestoreMessage(new OrderInventoryMessage(
                    saved.getId(),
                    saved.getOrderCode(),
                    inventoryItems
            ));
        }

        return toResponse(saved);
    }

    /** Xóa đơn hàng theo ID. */
    @Transactional
    public void delete(Long id) {
        if (!orderRepository.existsById(id)) {
            throw new ResourceNotFoundException("Không tìm thấy đơn hàng với mã ID: " + id);
        }
        orderRepository.deleteById(id);
    }
}
