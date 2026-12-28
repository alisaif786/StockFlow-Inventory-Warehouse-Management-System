package com.stockflow.inventory_management.controller;

import com.stockflow.inventory_management.dto.ProductRequestDto;
import com.stockflow.inventory_management.dto.ProductResponseDto;
import com.stockflow.inventory_management.dto.StockUpdateRequestDto;
import com.stockflow.inventory_management.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @PostMapping
    public ResponseEntity<ProductResponseDto> addProduct(@Valid @RequestBody ProductRequestDto productRequestDto){

        ProductResponseDto productResponse=
                productService.addProduct(productRequestDto);
        return ResponseEntity.
                status(HttpStatus.CREATED).
                body(productResponse);
    }

    @GetMapping
    public ResponseEntity<List<ProductResponseDto>> getAllProducts(){

        List<ProductResponseDto> response=
                productService.getAllProducts();

        return ResponseEntity.
                status(HttpStatus.OK)
                .body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductResponseDto> getProductById(@PathVariable Long id){

        ProductResponseDto response=
                productService.getProductById(id);

        return ResponseEntity.
                status(HttpStatus.OK)
                .body(response);

    }

    @PutMapping("/{id}")
    public ResponseEntity<ProductResponseDto> updateProduct(@PathVariable Long id, @Valid @RequestBody ProductRequestDto productRequestDto){

        ProductResponseDto response=
                productService.updateProduct(id, productRequestDto);

        return ResponseEntity.
                status(HttpStatus.OK).
                body(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteProductById(@PathVariable Long id){

        String response=
                productService.deleteProduct(id);

        return ResponseEntity.status(
                HttpStatus.OK
        ).body(response);
    }

    @GetMapping("/low-stock")
    public ResponseEntity<List<ProductResponseDto>> getLowStockProducts(){

        List<ProductResponseDto> response=
                productService.getLowStockProducts();

        return ResponseEntity.
                status(HttpStatus.OK).
                body(response);
    }

}
