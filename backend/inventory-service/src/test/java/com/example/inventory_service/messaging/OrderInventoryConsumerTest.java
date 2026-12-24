package com.example.inventory_service.messaging;

import com.example.inventory_service.dto.OrderInventoryMessage;
import com.example.inventory_service.entity.InventoryTransaction;
import com.example.inventory_service.service.InventoryService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Kiểm thử đơn vị cho OrderInventoryConsumer xử lý message tồn kho từ RabbitMQ.
 */
@ExtendWith(MockitoExtension.class)
class OrderInventoryConsumerTest {

    @Mock
    private InventoryService inventoryService;

    @InjectMocks
    private OrderInventoryConsumer consumer;

    @Test
    void handleOrderInventoryDeduct_validMessage_processesInventory() {
        OrderInventoryMessage message = new OrderInventoryMessage(
                10L,
                "ORD-10",
                List.of(new OrderInventoryMessage.OrderInventoryItem(1L, 1L, "Cà phê sữa", 2))
        );
        when(inventoryService.processOrderInventory(message)).thenReturn(List.of(
                new InventoryTransaction(1L, 1L, "Hạt cà phê", "EXPORT", BigDecimal.valueOf(2), 10L, "Xuất kho")
        ));

        consumer.handleOrderInventoryDeduct(message);

        verify(inventoryService).processOrderInventory(message);
    }

    @Test
    void handleOrderInventoryDeduct_invalidMessage_rejectsWithoutRequeue() {
        OrderInventoryMessage invalidMessage = new OrderInventoryMessage(null, "ORD-BAD", List.of());
        when(inventoryService.processOrderInventory(invalidMessage))
                .thenThrow(new IllegalArgumentException("Thông điệp không hợp lệ: thiếu hoặc sai orderId"));

        assertThrows(AmqpRejectAndDontRequeueException.class,
                () -> consumer.handleOrderInventoryDeduct(invalidMessage));
    }
}
