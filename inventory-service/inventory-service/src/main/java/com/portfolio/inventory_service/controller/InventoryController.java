package com.portfolio.inventory_service.controller;

import com.portfolio.inventory_service.dto.InventoryRequest;
import com.portfolio.inventory_service.dto.InventoryResponse;
import com.portfolio.inventory_service.facade.InventoryFacade;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/inventory")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryFacade inventoryFacade;

    @PostMapping
    public ResponseEntity<InventoryResponse> addStock(@Valid @RequestBody InventoryRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(inventoryFacade.addStock(request));
    }

    @GetMapping("/{skuCode}")
    public ResponseEntity<InventoryResponse> getStock(@PathVariable String skuCode) {
        return ResponseEntity.ok(inventoryFacade.getStock(skuCode));
    }

    @PostMapping("/deduct")
    public ResponseEntity<InventoryResponse> deductStock(@Valid @RequestBody InventoryRequest request) {
        return ResponseEntity.ok(inventoryFacade.deductStock(request));
    }
}