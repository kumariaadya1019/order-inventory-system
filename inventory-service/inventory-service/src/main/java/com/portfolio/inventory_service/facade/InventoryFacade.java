package com.portfolio.inventory_service.facade;

import com.portfolio.inventory_service.dto.InventoryRequest;
import com.portfolio.inventory_service.dto.InventoryResponse;
import com.portfolio.inventory_service.service.InventoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class InventoryFacade {

    private final InventoryService inventoryService;

    public InventoryResponse addStock(InventoryRequest request) {
        return inventoryService.addStock(request);
    }

    public InventoryResponse getStock(String skuCode) {
        return inventoryService.getStock(skuCode);
    }

    public InventoryResponse deductStock(InventoryRequest request) {
        return inventoryService.deductStock(request);
    }
}