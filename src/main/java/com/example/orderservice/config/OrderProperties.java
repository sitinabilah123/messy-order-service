package com.example.orderservice.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "order")
@Data
public class OrderProperties {
    private Discount discount;
    private Shipping shipping;
    private String productServiceUrl;

    @Data
    public static class Discount {
        private double vip;
        private double premium;
        private double regular;
        private double newCustomer;
    }

    @Data
    public static class Shipping {
        private double threshold;
        private double amount;
    }
}
