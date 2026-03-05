package com.qi.entity;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderStatus {
    private String orderId;
    private String status;
    private String message;
    private String productName;
    private LocalDateTime updateTime;

    public static OrderStatus create(String orderId, String status, String message) {
        OrderStatus orderStatus = new OrderStatus();
        orderStatus.setOrderId(orderId);
        orderStatus.setStatus(status);
        orderStatus.setMessage(message);
        orderStatus.setUpdateTime(LocalDateTime.now());
        return orderStatus;
    }
}