package com.portfolio.orderservice.facade;

import com.portfolio.orderservice.dto.OrderRequest;
import com.portfolio.orderservice.dto.OrderResponse;
import com.portfolio.orderservice.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class OrderFacade {

    private final OrderService orderService;

    public OrderResponse placeOrder(OrderRequest request) {
        return orderService.placeOrder(request);
    }

    public OrderResponse getOrderByNumber(String orderNumber) {
        return orderService.getOrderByNumber(orderNumber);
    }
}