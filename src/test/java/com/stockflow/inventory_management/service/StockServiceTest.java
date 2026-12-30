package com.stockflow.inventory_management.service;

import com.stockflow.inventory_management.dto.ProductResponseDto;
import com.stockflow.inventory_management.dto.StockUpdateRequestDto;
import com.stockflow.inventory_management.entity.Product;
import com.stockflow.inventory_management.entity.StockTransaction;
import com.stockflow.inventory_management.exception.ProductNotFoundException;
import com.stockflow.inventory_management.repository.ProductRepository;
import com.stockflow.inventory_management.repository.StockTransactionRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StockServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private StockTransactionRepository stockTransactionRepository;

    @InjectMocks
    private StockService stockService;

    @Test
    void shouldAddInventorySuccessfully() {

        // Arrange
        Product product = new Product();
        product.setId(1L);
        product.setName("HP-Laptop");
        product.setSku("HP-LP-100");
        product.setCategory("Electronics");
        product.setQuantity(10);
        product.setPrice(BigDecimal.valueOf(30000));
        product.setMinimumStock(5);

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));

        StockUpdateRequestDto dto = new StockUpdateRequestDto(5);

        // Act
        ProductResponseDto response =
                stockService.addInventoryToProduct(1L, dto);

        // Assert
        assertEquals(15, response.quantity());

        verify(productRepository, times(1)).save(product);

        verify(stockTransactionRepository, times(1))
                .save(any());
    }

    @Test
    void shouldThrowExceptionProductNotFound(){

        when(productRepository.findById(99L)).thenReturn(Optional.empty());

        StockUpdateRequestDto dto = new StockUpdateRequestDto(5);

        assertThrows(ProductNotFoundException.class,
                () -> stockService.addInventoryToProduct(99L, dto));

    }

    @Test
    void shouldSaveCorrectStockTransactionHistory() {

        Product product = new Product();
        product.setId(1L);
        product.setName("HP-Laptop");
        product.setSku("HP-LP-100");
        product.setQuantity(10);

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));

        StockUpdateRequestDto dto = new StockUpdateRequestDto(5);

        ArgumentCaptor<StockTransaction> captor =
                ArgumentCaptor.forClass(StockTransaction.class);

        stockService.addInventoryToProduct(1L, dto);

        verify(stockTransactionRepository).save(captor.capture());

        StockTransaction savedTransaction = captor.getValue();

        assertEquals("STOCK_IN", savedTransaction.getType());
        assertEquals(10, savedTransaction.getPreviousQuantity());
        assertEquals(5, savedTransaction.getQuantityChnaged());
        assertEquals(15, savedTransaction.getNewQuantity());
    }
}