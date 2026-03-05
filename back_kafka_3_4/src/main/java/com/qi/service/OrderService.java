package com.qi.service;

import com.qi.entity.Order;
import com.qi.entity.OrderStatus;
import com.qi.dto.OrderStatusResponse;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@Service
public class OrderService {

    private final List<OrderStatusResponse> recentStatuses = new CopyOnWriteArrayList<>();

    public void addOrderStatus(OrderStatus orderStatus) {
        OrderStatusResponse response = new OrderStatusResponse();
        response.setOrderId(orderStatus.getOrderId());
        response.setStatus(orderStatus.getStatus());
        response.setMessage(orderStatus.getMessage());
        response.setUpdateTime(orderStatus.getUpdateTime().toString());

        recentStatuses.add(0, response);

        // 只保留最近50条记录
        if (recentStatuses.size() > 50) {
            recentStatuses.remove(recentStatuses.size() - 1);
        }
    }

    public List<OrderStatusResponse> getRecentOrderStatuses() {
        return recentStatuses;
    }
}