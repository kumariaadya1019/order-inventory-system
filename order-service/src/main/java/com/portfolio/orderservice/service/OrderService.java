package com.portfolio.orderservice.service;

import com.portfolio.orderservice.client.InventoryClient;
import com.portfolio.orderservice.dto.InventoryRequest;
import com.portfolio.orderservice.dto.OrderPlacedEvent;
import com.portfolio.orderservice.dto.OrderRequest;
import com.portfolio.orderservice.dto.OrderResponse;
import com.portfolio.orderservice.entity.OrderEntity;
import com.portfolio.orderservice.exception.OrderNotFoundException;
import com.portfolio.orderservice.kafka.OrderEventProducer;
import com.portfolio.orderservice.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final InventoryClient inventoryClient;
    private final OrderEventProducer orderEventProducer;

    @Transactional
    public OrderResponse placeOrder(OrderRequest request) {
        // Call inventory-service to deduct stock first
        InventoryRequest inventoryRequest = new InventoryRequest(request.getSkuCode(), request.getQuantity());
        inventoryClient.deductStock(inventoryRequest);

        // Save order only if stock deduction succeeded
        OrderEntity order = OrderEntity.builder()
                .orderNumber(UUID.randomUUID().toString())
                .skuCode(request.getSkuCode())
                .quantity(request.getQuantity())
                .price(request.getPrice())
                .status("PLACED")
                .createdAt(LocalDateTime.now())
                .build();

        OrderEntity savedOrder = orderRepository.save(order);
        OrderPlacedEvent event = new OrderPlacedEvent(
                savedOrder.getId(),
                savedOrder.getSkuCode(),
                savedOrder.getQuantity(),
                "PLACED"
        );
        orderEventProducer.sendOrderPlacedEvent(event);
        return mapToResponse(savedOrder);
    }

    public OrderResponse getOrderByNumber(String orderNumber) {
        OrderEntity order = orderRepository.findByOrderNumber(orderNumber)
                .orElseThrow(() -> new OrderNotFoundException("Order not found: " + orderNumber));
        return mapToResponse(order);
    }

    private OrderResponse mapToResponse(OrderEntity order) {
        return OrderResponse.builder()
                .orderNumber(order.getOrderNumber())
                .skuCode(order.getSkuCode())
                .quantity(order.getQuantity())
                .price(order.getPrice())
                .status(order.getStatus())
                .createdAt(order.getCreatedAt())
                .build();
    }
}