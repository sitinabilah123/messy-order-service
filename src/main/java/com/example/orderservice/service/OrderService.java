package com.example.orderservice.service;

import com.example.orderservice.config.OrderProperties;
import com.example.orderservice.dto.OrderItemRequest;
import com.example.orderservice.dto.OrderRequest;
import com.example.orderservice.dto.OrderResponse;
import com.example.orderservice.dto.ProductDto;
import com.example.orderservice.exception.InsufficientStockException;
import com.example.orderservice.exception.ProductNotFoundException;
import com.example.orderservice.model.Order;
import com.example.orderservice.model.OrderItem;
import com.example.orderservice.repository.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final RestTemplate restTemplate;
    private final OrderProperties orderProperties;

    public OrderService(OrderRepository orderRepository, RestTemplate restTemplate, OrderProperties orderProperties) {
        this.orderRepository = orderRepository;
        this.restTemplate = restTemplate;
        this.orderProperties = orderProperties;
    }

    public OrderResponse makeOrder(OrderRequest request) {
        double discount = getDiscount(request.getCustomerType());
        double total = calculateTotal(request.getItems(), discount);
        Order order = new Order();
        order.setCustomerType(request.getCustomerType());
        order.setTotal(total);
        order.setStatus("PENDING");
        order.setItems(convertToEntityItems(request.getItems()));
        orderRepository.save(order);

        return new OrderResponse(order.getId(), order.getStatus(), order.getTotal());
    }

    public OrderResponse getOrder(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Order not found"));
        return new OrderResponse(order.getId(), order.getStatus(), order.getTotal());
    }

    public List<Long> getPopularProducts() {
        List<Order> allOrders = orderRepository.findAll();
        Map<Long, Integer> productCounts = new HashMap<>();

        for (Order order : allOrders) {
            for (OrderItem item : order.getItems()) {
                productCounts.merge(item.getProductId(), item.getQuantity(), Integer::sum);
            }
        }

        return productCounts.entrySet().stream()
                .sorted((a, b) -> b.getValue().compareTo(a.getValue()))
                .map(Map.Entry::getKey)
                .toList();
    }

    public OrderResponse updateStatus(Long id, String status) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
        order.setStatus(status);
        orderRepository.save(order);
        return new OrderResponse(order.getId(), order.getStatus(), order.getTotal());
    }

    private double getDiscount(String customerType) {
        return switch (customerType) {
            case "VIP" -> orderProperties.getDiscount().getVip();
            case "PREMIUM" -> orderProperties.getDiscount().getPremium();
            case "REGULAR" -> orderProperties.getDiscount().getRegular();
            case "NEW" -> orderProperties.getDiscount().getNewCustomer();
            default -> 0.0;
        };
    }

    private double calculateTotal(List<OrderItemRequest> items, double discount) {
        double subtotal = 0;
        for (OrderItemRequest item : items) {
            String url = orderProperties.getProductServiceUrl();
            ProductDto product = restTemplate.getForObject(url, ProductDto.class);
            if (product == null) {
                throw new ProductNotFoundException(item.getProductId());
            }
            if (product.getStock() < item.getQuantity()) {
                throw new InsufficientStockException(item.getProductId());
            }

            subtotal += product.getPrice() * item.getQuantity();
        }

        double finalTotal = subtotal - (subtotal * discount);
        if (finalTotal > orderProperties.getShipping().getThreshold()) {
            finalTotal -= orderProperties.getShipping().getAmount();
        }
        return finalTotal;
    }

    private List<OrderItem> convertToEntityItems(List<OrderItemRequest> requests) {
        return requests.stream()
                .map(r -> {
                    OrderItem item = new OrderItem();
                    item.setProductId(r.getProductId());
                    item.setQuantity(r.getQuantity());
                    return item;
                })
                .toList();
    }
}
