package com.portfolio.orderservice.client;

import com.portfolio.orderservice.dto.InventoryRequest;
import com.portfolio.orderservice.dto.InventoryResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "inventory-service", url = "${inventory.service.url}")
public interface InventoryClient {

    @GetMapping("/api/v1/inventory/{skuCode}")
    InventoryResponse getStock(@PathVariable("skuCode") String skuCode);

    @PostMapping("/api/v1/inventory/deduct")
    InventoryResponse deductStock(@RequestBody InventoryRequest request);
}