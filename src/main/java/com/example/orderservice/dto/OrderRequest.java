package com.example.orderservice.dto;

import lombok.Data;

import java.util.List;

@Data
public class OrderRequest {
    private String customerType;
    private List<OrderItemRequest> items;
}
