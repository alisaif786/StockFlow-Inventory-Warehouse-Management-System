package com.stockflow.inventory_management.service;

import com.stockflow.inventory_management.dto.ProductResponseDto;
import com.stockflow.inventory_management.dto.StockTransactionResponseDto;
import com.stockflow.inventory_management.dto.StockUpdateRequestDto;
import com.stockflow.inventory_management.entity.Product;
import com.stockflow.inventory_management.entity.StockTransaction;
import com.stockflow.inventory_management.exception.ProductNotFoundException;
import com.stockflow.inventory_management.repository.ProductRepository;
import com.stockflow.inventory_management.repository.StockTransactionRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@Slf4j
public class StockService {

    private ProductRepository productRepository;
    private StockTransactionRepository stockTransactionRepository;

    public StockService(ProductRepository productRepository,
                        StockTransactionRepository  stockTransactionRepository) {
        this.productRepository = productRepository;
        this.stockTransactionRepository = stockTransactionRepository;
    }

    @Transactional
    public ProductResponseDto addInventoryToProduct(Long id, StockUpdateRequestDto stockUpdateRequestDto){

        Product product=
                productRepository.findById(id)
                        .orElseThrow(()->new ProductNotFoundException(("Product not found with id: "+id)));

        Integer quantity=
                product.getQuantity()+stockUpdateRequestDto.quantity();

        StockTransaction stock= new StockTransaction();
        stock.setType("STOCK_IN");
        stock.setPreviousQuantity(product.getQuantity());
        log.info("Current Quantity: "+product.getQuantity());
        stock.setQuantityChnaged(stockUpdateRequestDto.quantity());

        product.setQuantity(quantity);
        productRepository.save(product);

        stock.setNewQuantity(product.getQuantity());
        log.info("Current Quantity: "+product.getQuantity());
        stock.setCreatedAt(LocalDateTime.now());
        stock.setProduct(product);

        stockTransactionRepository.save(stock);


        log.info("Stock updated successfully!");

        return new ProductResponseDto(
                product.getId(),
                product.getName(),
                product.getSku(),
                product.getCategory(),
                product.getQuantity(),
                product.getPrice(),
                product.getMinimumStock()
        );
    }

    @Transactional
    public ProductResponseDto removeInventoryToProduct(Long id, StockUpdateRequestDto stockUpdateRequestDto){

        Product product=
                productRepository.findById(id)
                        .orElseThrow(()->new ProductNotFoundException(("Product not found with id: "+id)));

        if (product.getQuantity()<stockUpdateRequestDto.quantity()) {
            throw new IllegalArgumentException("Insufficient stock available");
        }

        Integer quantity=
                product.getQuantity()-stockUpdateRequestDto.quantity();

        StockTransaction stock= new StockTransaction();
        stock.setType("STOCK_OUT");
        stock.setPreviousQuantity(product.getQuantity());
        log.info("Current Quantity: "+product.getQuantity());
        stock.setQuantityChnaged(stockUpdateRequestDto.quantity());

        product.setQuantity(quantity);
        productRepository.save(product);

        stock.setNewQuantity(product.getQuantity());
        log.info("Current Quantity: "+product.getQuantity());
        stock.setCreatedAt(LocalDateTime.now());
        stock.setProduct(product);

        stockTransactionRepository.save(stock);


        log.info("Stock updated successfully!");

        return new ProductResponseDto(
                product.getId(),
                product.getName(),
                product.getSku(),
                product.getCategory(),
                product.getQuantity(),
                product.getPrice(),
                product.getMinimumStock()
        );
    }

    public List<StockTransactionResponseDto> viewTransacionsHistory(Long id){

        List<StockTransaction> stocks=
                stockTransactionRepository.findByProductId(id);

        List<StockTransactionResponseDto> transactionHistory
                =new ArrayList<StockTransactionResponseDto>();

        for(StockTransaction stock : stocks) {
            transactionHistory.add(new StockTransactionResponseDto(
                    stock.getId(),
                    stock.getType(),
                    stock.getPreviousQuantity(),
                    stock.getQuantityChnaged(),
                    stock.getNewQuantity(),
                    stock.getCreatedAt()
            ));
        }
        return transactionHistory;
    }
}
