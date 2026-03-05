package com.qi.entity;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Order {
    private String orderId;
    private String productName;
    private Integer quantity;
    private Double price;
    private String status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    public static Order createOrder(String productName, Integer quantity, Double price) {
        Order order = new Order();
        order.setOrderId(UUID.randomUUID().toString());
        order.setProductName(productName);
        order.setQuantity(quantity);
        order.setPrice(price);
        order.setStatus("PENDING");
        order.setCreateTime(LocalDateTime.now());
        order.setUpdateTime(LocalDateTime.now());
        return order;
    }
}