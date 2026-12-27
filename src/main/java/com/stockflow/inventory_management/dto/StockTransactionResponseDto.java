package com.stockflow.inventory_management.dto;

import com.stockflow.inventory_management.entity.Product;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

import java.time.LocalDateTime;

public record StockTransactionResponseDto(

        Long id,

        String type,

        Integer previousQuantity,

        Integer quantityChnaged,

        Integer newQuantity,

        LocalDateTime createdAt
) {
}
