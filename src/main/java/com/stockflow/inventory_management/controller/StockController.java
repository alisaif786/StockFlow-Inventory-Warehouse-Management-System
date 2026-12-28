package com.stockflow.inventory_management.controller;

import com.stockflow.inventory_management.dto.ProductResponseDto;
import com.stockflow.inventory_management.dto.StockTransactionResponseDto;
import com.stockflow.inventory_management.dto.StockUpdateRequestDto;
import com.stockflow.inventory_management.service.StockService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/stocks")
public class StockController {

    public StockService stockService;

    public StockController(StockService stockService) {
        this.stockService = stockService;
    }

    @PatchMapping("/{id}/stock-in")
    public ResponseEntity<ProductResponseDto> addInventoryToProduct(@PathVariable Long id,
                                                                    @Valid @RequestBody StockUpdateRequestDto stockUpdateRequestDto){
        ProductResponseDto response=
                stockService.addInventoryToProduct(id ,stockUpdateRequestDto);

        return ResponseEntity.status(
                HttpStatus.CREATED
        ).body(response);
    }

    @PatchMapping("/{id}/stock-out")
    public ResponseEntity<ProductResponseDto> removeInventoryToProduct(@PathVariable Long id,
                                                                    @Valid @RequestBody StockUpdateRequestDto stockUpdateRequestDto){
        ProductResponseDto response=
                stockService.removeInventoryToProduct(id ,stockUpdateRequestDto);

        return ResponseEntity.status(
                HttpStatus.CREATED
        ).body(response);
    }

    @GetMapping("/{id}/transactions")
    public ResponseEntity<List<StockTransactionResponseDto>> viewTransactions(@PathVariable Long id){

        List<StockTransactionResponseDto> response=
                stockService.viewTransacionsHistory(id);

        return ResponseEntity.
                status(HttpStatus.OK).
                body(response);
    }

}
