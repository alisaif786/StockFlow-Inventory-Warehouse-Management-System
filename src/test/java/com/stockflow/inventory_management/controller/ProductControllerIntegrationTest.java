package com.stockflow.inventory_management.controller;

import com.stockflow.inventory_management.dto.ProductRequestDto;
import com.stockflow.inventory_management.entity.Product;
import com.stockflow.inventory_management.repository.ProductRepository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class ProductControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ProductRepository productRepository;

    @Test
    void shouldCreateProductSuccessfully() throws Exception {

        String requestJson = """
                {
                    "name": "HP Laptop",
                    "sku": "HP-TEST-001",
                    "category": "Electronics",
                    "quantity": 20,
                    "price": 45000.00,
                    "minimumStock": 5
                }
                """;

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))

                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.name").value("HP Laptop"))
                .andExpect(jsonPath("$.sku").value("HP-TEST-001"))
                .andExpect(jsonPath("$.category").value("Electronics"))
                .andExpect(jsonPath("$.quantity").value(20))
                .andExpect(jsonPath("$.price").value(45000.00))
                .andExpect(jsonPath("$.minimumStock").value(5));

        // Verify that the product was actually persisted in H2
        Product savedProduct =
                productRepository.findBySku("HP-TEST-001").orElseThrow();

        assertEquals(20, savedProduct.getQuantity());
    }

    @Test
    void shouldRejectProductWhenNameIsBlank() throws Exception {

        String requestJson = """
            {
                "name": "",
                "sku": "HP-TEST-002",
                "category": "Electronics",
                "quantity": 20,
                "price": 45000.00,
                "minimumStock": 5
            }
            """;

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isBadRequest());

        assertEquals(0, productRepository.count());
    }
    @Test
    void shouldRejectProductWhenSkuAlreadyExists() throws Exception {

        productRepository.deleteAll();

        String firstProduct = """
            {
                "name": "HP Laptop",
                "sku": "HP-DUP-001",
                "category": "Electronics",
                "quantity": 20,
                "price": 45000.00,
                "minimumStock": 5
            }
            """;

        String secondProduct = """
            {
                "name": "Dell Laptop",
                "sku": "HP-DUP-001",
                "category": "Electronics",
                "quantity": 10,
                "price": 50000.00,
                "minimumStock": 3
            }
            """;

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(firstProduct))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(secondProduct))
                .andExpect(status().isConflict());

        assertEquals(1, productRepository.count());
    }
    @Test
    void shouldGetProductByIdSuccessfully() throws Exception {

        String requestJson = """
            {
                "name": "Lenovo ThinkPad",
                "sku": "LEN-TEST-001",
                "category": "Electronics",
                "quantity": 15,
                "price": 65000.00,
                "minimumStock": 5
            }
            """;

        String response = mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        Long productId = Long.parseLong(
                com.jayway.jsonpath.JsonPath.read(response, "$.id").toString()
        );

        mockMvc.perform(
                        org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                                .get("/api/products/" + productId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(productId))
                .andExpect(jsonPath("$.name").value("Lenovo ThinkPad"))
                .andExpect(jsonPath("$.sku").value("LEN-TEST-001"))
                .andExpect(jsonPath("$.quantity").value(15));
    }
    @Test
    void shouldReturn404WhenProductDoesNotExist() throws Exception {

        mockMvc.perform(
                        get("/api/products/999999")
                )
                .andExpect(status().isNotFound());
    }
    @Test
    void shouldUpdateProductSuccessfully() throws Exception {

        String createRequest = """
            {
                "name": "HP Laptop",
                "sku": "HP-UPD-001",
                "category": "Electronics",
                "quantity": 10,
                "price": 45000.00,
                "minimumStock": 5
            }
            """;

        String response = mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createRequest))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        Long productId = Long.parseLong(
                com.jayway.jsonpath.JsonPath.read(response, "$.id").toString()
        );

        String updateRequest = """
            {
                "name": "HP EliteBook",
                "sku": "HP-UPD-001",
                "category": "Business Laptop",
                "quantity": 25,
                "price": 55000.00,
                "minimumStock": 8
            }
            """;

        mockMvc.perform(put("/api/products/" + productId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateRequest))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("HP EliteBook"))
                .andExpect(jsonPath("$.category").value("Business Laptop"))
                .andExpect(jsonPath("$.quantity").value(25))
                .andExpect(jsonPath("$.price").value(55000.00))
                .andExpect(jsonPath("$.minimumStock").value(8));
    }
    @Test
    void shouldDeleteProductSuccessfully() throws Exception {

        String requestJson = """
            {
                "name": "Dell Monitor",
                "sku": "DELL-DEL-001",
                "category": "Electronics",
                "quantity": 10,
                "price": 12000.00,
                "minimumStock": 3
            }
            """;

        String response = mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        Long productId = Long.parseLong(
                com.jayway.jsonpath.JsonPath.read(response, "$.id").toString()
        );

        mockMvc.perform(delete("/api/products/" + productId))
                .andExpect(status().isOk());

        assertFalse(productRepository.existsById(productId));
    }
    @Test
    void shouldReturnLowStockProducts() throws Exception {

        String requestJson = """
            {
                "name": "Logitech Mouse",
                "sku": "LOG-LOW-001",
                "category": "Accessories",
                "quantity": 3,
                "price": 800.00,
                "minimumStock": 5
            }
            """;

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/products/low-stock"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].sku").value("LOG-LOW-001"))
                .andExpect(jsonPath("$[0].quantity").value(3))
                .andExpect(jsonPath("$[0].minimumStock").value(5));
    }
    @Test
    void shouldReturnProductsWithPagination() throws Exception {

        productRepository.deleteAll();

        for (int i=1; i<=5; i++) {

            String requestJson = """
                {
                    "name": "Product %d",
                    "sku": "PAGE-%03d",
                    "category": "Electronics",
                    "quantity": 10,
                    "price": 1000.00,
                    "minimumStock": 2
                }
                """.formatted(i, i);

            mockMvc.perform(post("/api/products")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestJson))
                    .andExpect(status().isCreated());
        }

        mockMvc.perform(get("/api/products")
                        .param("page", "0")
                        .param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.number").value(0))
                .andExpect(jsonPath("$.size").value(2))
                .andExpect(jsonPath("$.totalElements").value(5))
                .andExpect(jsonPath("$.totalPages").value(3));
    }
}