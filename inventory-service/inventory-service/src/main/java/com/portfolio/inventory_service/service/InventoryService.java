package com.portfolio.inventory_service.service;

import com.portfolio.inventory_service.dto.InventoryRequest;
import com.portfolio.inventory_service.dto.InventoryResponse;
import com.portfolio.inventory_service.entity.InventoryEntity;
import com.portfolio.inventory_service.exception.InsufficientStockException;
import com.portfolio.inventory_service.exception.ResourceNotFoundException;
import com.portfolio.inventory_service.repository.InventoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class InventoryService {

    private final InventoryRepository inventoryRepository;

    @Transactional
    public InventoryResponse addStock(InventoryRequest request) {
        InventoryEntity inventory = inventoryRepository.findBySkuCode(request.skuCode())
                .map(existing -> {
                    existing.setQuantity(existing.getQuantity() + request.quantity());
                    return existing;
                })
                .orElseGet(() -> InventoryEntity.builder()
                        .skuCode(request.skuCode())
                        .quantity(request.quantity())
                        .build());

        InventoryEntity saved = inventoryRepository.save(inventory);
        return new InventoryResponse(saved.getSkuCode(), saved.getQuantity(), saved.getQuantity() > 0);
    }

    @Transactional(readOnly = true)
    public InventoryResponse getStock(String skuCode) {
        InventoryEntity inventory = inventoryRepository.findBySkuCode(skuCode)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with SKU: " + skuCode));
        return new InventoryResponse(inventory.getSkuCode(), inventory.getQuantity(), inventory.getQuantity() > 0);
    }

    @Transactional
    public InventoryResponse deductStock(InventoryRequest request) {
        InventoryEntity inventory = inventoryRepository.findBySkuCode(request.skuCode())
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with SKU: " + request.skuCode()));

        if (inventory.getQuantity() < request.quantity()) {
            throw new InsufficientStockException("Insufficient stock for SKU: " + request.skuCode());
        }

        inventory.setQuantity(inventory.getQuantity() - request.quantity());
        InventoryEntity updated = inventoryRepository.save(inventory);
        return new InventoryResponse(updated.getSkuCode(), updated.getQuantity(), updated.getQuantity() > 0);
    }
}