package com.qi.kafka;

import com.qi.config.OrderWebSocketHandler;
import com.qi.entity.Order;
import com.qi.entity.OrderStatus;
import com.qi.kafka.OrderConsumer;
import com.qi.kafka.OrderProducer;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Component
public class OrderConsumer {

    @Autowired
    private OrderProducer orderProducer;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private OrderWebSocketHandler orderWebSocketHandler;

    // 模拟订单处理状态
    private final ConcurrentHashMap<String, Order> orderStore = new ConcurrentHashMap<>();
    private final Random random = new Random();

    @KafkaListener(topics = "${spring.kafka.topics.order-topic}",
            groupId = "${spring.kafka.consumer.group-id}",
            containerFactory = "kafkaListenerContainerFactory")
    public void consumeOrder(Order order) {
        log.info("接收到订单: {}", order);

        try {
            // 模拟订单处理
            orderStore.put(order.getOrderId(), order);

            // 模拟处理时间
            Thread.sleep(2000);

            // 随机生成处理结果
            String status = random.nextInt(10) > 2 ? "SUCCESS" : "FAILED";
            String message = status.equals("SUCCESS") ? "订单处理成功" : "订单处理失败";

            // 更新订单状态
            order.setStatus(status);
            order.setUpdateTime(LocalDateTime.now());

            // 发送状态更新
            OrderStatus orderStatus = OrderStatus.create(
                    order.getOrderId(),
                    status,
                    message
            );
            orderProducer.sendOrderStatus(orderStatus);

            log.info("订单处理完成: {} - {}", order.getOrderId(), status);
            orderWebSocketHandler.broadcastOrderStatus(orderStatus);
        } catch (Exception e) {
            log.error("订单处理异常: {}", order.getOrderId(), e);

            OrderStatus errorStatus = OrderStatus.create(
                    order.getOrderId(),
                    "ERROR",
                    "处理异常: " + e.getMessage()
            );
            orderProducer.sendOrderStatus(errorStatus);
        }
    }
}