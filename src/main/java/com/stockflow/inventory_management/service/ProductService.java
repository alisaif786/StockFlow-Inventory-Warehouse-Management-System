package com.stockflow.inventory_management.service;

import com.stockflow.inventory_management.dto.ProductRequestDto;
import com.stockflow.inventory_management.dto.ProductResponseDto;
import com.stockflow.inventory_management.dto.StockUpdateRequestDto;
import com.stockflow.inventory_management.entity.Product;
import com.stockflow.inventory_management.exception.DuplicateSkuException;
import com.stockflow.inventory_management.exception.ProductNotFoundException;
import com.stockflow.inventory_management.repository.ProductRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@Slf4j
public class ProductService {

    private ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public ProductResponseDto addProduct(ProductRequestDto productRequestDto) {

        Product product = new Product();
        product.setName(productRequestDto.name());
        product.setSku(productRequestDto.sku());
        product.setPrice(productRequestDto.price());
        product.setQuantity(productRequestDto.quantity());
        product.setCategory(productRequestDto.category());
        product.setMinimumStock(productRequestDto.minimumStock());

        if(productRepository.existsBySku(productRequestDto.sku())) {
            throw new DuplicateSkuException("SKU can't be DUPLICATE!!");
        }
        Product respose=
                productRepository.save(product);

        ProductResponseDto productResponseDto=new ProductResponseDto(
                respose.getId(), respose.getName(),
                respose.getSku(), respose.getCategory(), respose.getQuantity(), respose.getPrice(),
                respose.getMinimumStock()
        );

        return productResponseDto;
    }


    public Page<ProductResponseDto> getAllProducts(Pageable pageable) {

        Page<Product> products=
                productRepository.findAll(pageable);

        Page<ProductResponseDto> response =
                products.map(this::convertToDto);

        return response;
    }
    private ProductResponseDto convertToDto(Product product) {

        ProductResponseDto dto = new ProductResponseDto(
                product.getId(), product.getName(),
                product.getSku(), product.getCategory(), product.getQuantity(), product.getPrice(),
                product.getMinimumStock()
        );
        return dto;
    }

    public ProductResponseDto getProductById(Long id){

        Product product=
                productRepository.findById(id).
                        orElseThrow(()->new ProductNotFoundException("Product not found with id: "+id));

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

    public ProductResponseDto updateProduct(Long id, ProductRequestDto productRequestDto) {

        Product product=
                productRepository.findById(id).
                        orElseThrow(()->new ProductNotFoundException(("Product not found with id: "+id)));

        product.setName(productRequestDto.name());
        product.setSku(productRequestDto.sku());
        product.setPrice(productRequestDto.price());
        product.setQuantity(productRequestDto.quantity());
        product.setCategory(productRequestDto.category());
        product.setMinimumStock(productRequestDto.minimumStock());

        Product updatedProduct=productRepository.save(product);

        return new ProductResponseDto(
                updatedProduct.getId(),
                updatedProduct.getName(),
                updatedProduct.getSku(),
                updatedProduct.getCategory(),
                updatedProduct.getQuantity(),
                updatedProduct.getPrice(),
                updatedProduct.getMinimumStock()
        );
    }

    public String deleteProduct(Long id){

        Product product=
                productRepository.findById(id).
                        orElseThrow(()->new ProductNotFoundException(("Product not found with id: "+id)));

        productRepository.delete(product);

        return "Product has been deleted Successfully!";

    }

    public List<ProductResponseDto> getLowStockProducts(){

        List<Product> lowStockProducts=
                productRepository.findLowStock();

        List<ProductResponseDto> productResponseDtos=new ArrayList<>();

        for(Product product:lowStockProducts){
            productResponseDtos.add(new  ProductResponseDto(
                    product.getId(),
                    product.getName(),
                    product.getSku(),
                    product.getCategory(),
                    product.getQuantity(),
                    product.getPrice(),
                    product.getMinimumStock()
            ));
        }

        return productResponseDtos;
    }
}
