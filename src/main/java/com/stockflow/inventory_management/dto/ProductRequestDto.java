package com.stockflow.inventory_management.dto;

import jakarta.persistence.Column;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;

import java.math.BigDecimal;

public record ProductRequestDto(String name, String sku, String category,
                                Integer quantity, BigDecimal price, Integer minimumStock) {

}
