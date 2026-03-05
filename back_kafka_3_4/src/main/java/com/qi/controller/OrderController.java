package com.qi.controller;

import com.qi.entity.Order;
import com.qi.kafka.OrderProducer;
import com.qi.service.OrderService;
import com.qi.dto.OrderRequest;
import com.qi.dto.OrderStatusResponse;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@CrossOrigin(origins = "http://localhost:5173")
public class OrderController {

    @Autowired
    private OrderProducer orderProducer;

    @Autowired
    private OrderService orderService;

    @PostMapping
    public Order createOrder(@RequestBody OrderRequest request) {
        Order order = Order.createOrder(
                request.getProductName(),
                request.getQuantity(),
                request.getPrice()
        );

        orderProducer.sendOrder(order);
        return order;
    }

    @GetMapping("/status")
    public List<OrderStatusResponse> getOrderStatuses() {
        return orderService.getRecentOrderStatuses();
    }
}


