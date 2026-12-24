package com.stockflow.inventory_management.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.Getter;

import java.math.BigDecimal;

@Entity
@Table(name = "products")
@Data
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @NotNull
    private String name;

    @Getter
    @Column(nullable = false, unique = true)
    private String sku;

    private String category;

    private Integer quantity;

    private BigDecimal price;

    private Integer minimumStock;
}
