package com.stockflow.inventory_management.controller;

import com.stockflow.inventory_management.dto.ProductRequestDto;
import com.stockflow.inventory_management.dto.ProductResponseDto;
import com.stockflow.inventory_management.service.ProductService;
import jakarta.validation.Valid;

import lombok.Builder;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static tools.jackson.databind.util.ClassUtil.defaultValue;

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
    public ResponseEntity<Page<ProductResponseDto>> getAllProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "name") String sortBy,
            @RequestParam(defaultValue = "asc") String order){

        if (size > 100) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Page size cannot exceed 100"
            );
        }

        Sort sort = order.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

       Pageable pageable= PageRequest.of(page,size, sort);

        Page<ProductResponseDto> response=
                productService.getAllProducts(pageable);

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
