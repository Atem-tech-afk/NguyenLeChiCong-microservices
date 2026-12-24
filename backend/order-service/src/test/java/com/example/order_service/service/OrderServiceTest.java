package com.example.order_service.service;

import com.example.order_service.client.ProductClient;
import com.example.order_service.dto.OrderInventoryMessage;
import com.example.order_service.dto.OrderItemRequest;
import com.example.order_service.dto.OrderRequest;
import com.example.order_service.dto.OrderResponse;
import com.example.order_service.dto.ProductResponse;
import com.example.order_service.entity.Order;
import com.example.order_service.messaging.OrderInventoryProducer;
import com.example.order_service.repository.OrderRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Kiểm thử đơn vị cho {@link OrderService}.
 */
@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private ProductClient productClient;

    @Mock
    private OrderInventoryProducer orderInventoryProducer;

    @InjectMocks
    private OrderService orderService;

    @Test
    void createOrder_fetchesProductViaRestClientAndPublishesInventoryMessage() {
        when(productClient.getById(1L)).thenReturn(new ProductResponse(1L, "Trà đào", BigDecimal.valueOf(35000)));
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> {
            Order o = inv.getArgument(0);
            o.setId(99L);
            return o;
        });

        OrderRequest request = new OrderRequest(
                "Nguyễn Văn A",
                "0901234567",
                List.of(new OrderItemRequest(1L, 2))
        );

        OrderResponse response = orderService.createOrder(request);

        assertEquals(99L, response.id());
        assertEquals(BigDecimal.valueOf(70000), response.totalAmount());

        ArgumentCaptor<OrderInventoryMessage> captor = ArgumentCaptor.forClass(OrderInventoryMessage.class);
        verify(orderInventoryProducer).sendInventoryDeductMessage(captor.capture());
        OrderInventoryMessage sent = captor.getValue();
        assertEquals(99L, sent.orderId());
        assertEquals(1, sent.items().size());
        assertEquals(1L, sent.items().get(0).menuItemId());
        assertEquals(2, sent.items().get(0).quantity());
    }
}
