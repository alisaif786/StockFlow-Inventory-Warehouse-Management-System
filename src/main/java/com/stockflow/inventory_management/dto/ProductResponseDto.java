package com.stockflow.inventory_management.dto;

import java.math.BigDecimal;

public record ProductResponseDto(
        Long id, String name, String sku,
        String category, Integer quantity, BigDecimal price,
        Integer minimumStock) {


}

