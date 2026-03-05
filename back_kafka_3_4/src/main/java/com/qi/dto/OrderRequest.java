package com.qi.dto;

import lombok.Data;

@Data
public class OrderRequest {
    private String productName;
    private Integer quantity;
    private Double price;
}
