package com.qi.kafka;

import com.qi.entity.Order;
import com.qi.entity.OrderStatus;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Component;
import org.springframework.util.concurrent.ListenableFuture;
import org.springframework.util.concurrent.ListenableFutureCallback;

@Slf4j
@Component
public class OrderProducer {

    @Value("${spring.kafka.topics.order-topic}")
    private String orderTopic;

    @Value("${spring.kafka.topics.order-status-topic}")
    private String orderStatusTopic;

    @Autowired
    private KafkaTemplate<String, Object> kafkaTemplate;

    public void sendOrder(Order order) {
        ListenableFuture<SendResult<String, Object>> future =
                kafkaTemplate.send(orderTopic, order.getOrderId(), order);

        future.addCallback(new ListenableFutureCallback<SendResult<String, Object>>() {

            @Override
            public void onSuccess(SendResult<String, Object> result) {
                log.info("订单发送成功: {}, partition: {}",
                        order.getOrderId(), result.getRecordMetadata().partition());
            }

            @Override
            public void onFailure(Throwable ex) {
                log.error("订单发送失败: {}", order.getOrderId(), ex);
            }
        });
    }

    public void sendOrderStatus(OrderStatus orderStatus) {
        kafkaTemplate.send(orderStatusTopic, orderStatus.getOrderId(), orderStatus);
    }
}