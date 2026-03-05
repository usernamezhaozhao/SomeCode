package com.qi.dto;

import lombok.Data;

@Data
public class OrderStatusResponse {
    private String orderId;
    private String productName;
    private String status;
    private String message;
    private String updateTime;
}
