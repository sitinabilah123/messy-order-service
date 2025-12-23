package com.example.orderservice.dto;

import jakarta.validation.constraints.Min;
import lombok.Data;
import org.antlr.v4.runtime.misc.NotNull;

@Data
public class OrderItemRequest {

    @NotNull
    private Long productId;

    @Min(1)
    private int quantity;
}
