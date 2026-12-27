package com.stockflow.inventory_management.repository;

import com.stockflow.inventory_management.entity.StockTransaction;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StockTransactionRepository extends JpaRepository<StockTransaction, Long> {


}
