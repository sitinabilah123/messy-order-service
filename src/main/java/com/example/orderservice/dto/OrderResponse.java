package com.example.orderservice.dto;

import lombok.Data;

@Data
public class OrderResponse {

    private Long id;
    private String status;
    private Double total;

    public OrderResponse(Long id, String status, Double total) {
        this.id = id;
        this.status = status;
        this.total = total;
    }
}
