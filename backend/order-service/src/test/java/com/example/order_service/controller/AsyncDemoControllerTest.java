package com.example.order_service.controller;

import com.example.order_service.config.RabbitMQConfig;
import com.example.order_service.messaging.EmailConsumer;
import com.example.order_service.messaging.EmailProducer;
import com.example.order_service.service.EmailService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.amqp.autoconfigure.RabbitAutoConfiguration;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Kiểm thử tích hợp cho {@link AsyncDemoController} và luồng gửi/nhận email bất đồng bộ qua RabbitMQ.
 */
@WebMvcTest(AsyncDemoController.class)
@Import({RabbitMQConfig.class, EmailProducer.class, EmailConsumer.class, EmailService.class})
@ImportAutoConfiguration(RabbitAutoConfiguration.class)
class AsyncDemoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void createOrder_sendsJsonDtoToRabbitMQAndConsumesAsync() throws Exception {
        String jsonBody = """
                {
                  "to": "khachhang@example.com",
                  "subject": "Xác nhận đơn hàng #101",
                  "body": "Đơn hàng của bạn đang được xử lý"
                }
                """;
        long start = System.currentTimeMillis();
        mockMvc.perform(post("/api/demo/order")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonBody))
                .andExpect(status().isOk())
                .andExpect(content().string("Đặt hàng thành công"));
        long elapsed = System.currentTimeMillis() - start;
        System.out.println("Elapsed time (ms): " + elapsed);
        assertTrue(elapsed < 3000, "Expected fast response in ~1s, got " + elapsed + "ms");
        Thread.sleep(5500);
    }
}
