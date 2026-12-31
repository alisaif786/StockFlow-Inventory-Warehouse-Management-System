package com.stockflow.inventory_management.repository;

import com.stockflow.inventory_management.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {

    boolean existsBySku(String sku);

    @Query("SELECT e FROM Product e WHERE e.quantity<=e.minimumStock")
    List<Product> findLowStock();

    Optional<Product> findBySku(String sku);
}
