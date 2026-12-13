package com.portfolio.inventory_service.dto;

public record InventoryResponse(
        String skuCode,
        Integer availableQuantity,
        boolean inStock
) {}