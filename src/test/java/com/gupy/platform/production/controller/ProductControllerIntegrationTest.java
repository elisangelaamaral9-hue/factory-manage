package com.gupy.platform.production.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gupy.platform.production.domain.Product;
import com.gupy.platform.production.domain.RawMaterial;
import com.gupy.platform.production.dto.ProductRequestDTO;
import com.gupy.platform.production.repository.ProductRepository;
import com.gupy.platform.production.repository.RawMaterialRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.result.MockMvcResultHandlers;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for ProductController.
 * Tests the complete API flow with real HTTP requests and database interaction.
 */
@SpringBootTest
@AutoConfigureMockMvc
@DisplayName("ProductController Integration Tests")
@Transactional
class ProductControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private RawMaterialRepository rawMaterialRepository;

    @Autowired
    private ObjectMapper objectMapper;

    private Product testProduct;

    @BeforeEach
    void setUp() {
        // Clean up before each test
        productRepository.deleteAll();
        rawMaterialRepository.deleteAll();

        // Create test product
        testProduct = new Product();
        testProduct.setCode("PROD001");
        testProduct.setName("Test Product");
        testProduct.setUnitPrice(new BigDecimal("100.00"));
        testProduct = productRepository.save(testProduct);
    }

    @Test
    @DisplayName("GET /api/products - Should return all products")
    void testGetAllProducts() throws Exception {
        mockMvc.perform(get("/api/products")
                .contentType(MediaType.APPLICATION_JSON))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))))
                .andExpect(jsonPath("$[0].id", notNullValue()))
                .andExpect(jsonPath("$[0].code", equalTo("PROD001")))
                .andExpect(jsonPath("$[0].name", equalTo("Test Product")));
    }

    @Test
    @DisplayName("GET /api/products/{id} - Should return product by ID")
    void testGetProductById() throws Exception {
        mockMvc.perform(get("/api/products/{id}", testProduct.getId())
                .contentType(MediaType.APPLICATION_JSON))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", equalTo(testProduct.getId().intValue())))
                .andExpect(jsonPath("$.code", equalTo("PROD001")))
                .andExpect(jsonPath("$.name", equalTo("Test Product")))
                .andExpect(jsonPath("$.unitPrice", equalTo(100.00)));
    }

    @Test
    @DisplayName("GET /api/products/{id} - Should return 404 for non-existent product")
    void testGetProductByIdNotFound() throws Exception {
        mockMvc.perform(get("/api/products/999")
                .contentType(MediaType.APPLICATION_JSON))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", equalTo(404)))
                .andExpect(jsonPath("$.message", containsString("Product not found")));
    }

    @Test
    @DisplayName("POST /api/products - Should create new product")
    void testCreateProduct() throws Exception {
        ProductRequestDTO requestDTO = ProductRequestDTO.builder()
                .code("PROD002")
                .name("New Product")
                .unitPrice(new BigDecimal("150.00"))
                .build();

        mockMvc.perform(post("/api/products")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(requestDTO)))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.code", equalTo("PROD002")))
                .andExpect(jsonPath("$.name", equalTo("New Product")))
                .andExpect(jsonPath("$.unitPrice", equalTo(150.00)));
    }

    @Test
    @DisplayName("POST /api/products - Should return 400 for invalid product")
    void testCreateProductInvalid() throws Exception {
        ProductRequestDTO requestDTO = ProductRequestDTO.builder()
                .code("")  // Empty code - should fail validation
                .name("Invalid Product")
                .unitPrice(new BigDecimal("100.00"))
                .build();

        mockMvc.perform(post("/api/products")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(requestDTO)))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("PUT /api/products/{id} - Should update existing product")
    void testUpdateProduct() throws Exception {
        ProductRequestDTO requestDTO = ProductRequestDTO.builder()
                .code("PROD001_UPD")
                .name("Updated Product")
                .unitPrice(new BigDecimal("200.00"))
                .build();

        mockMvc.perform(put("/api/products/{id}", testProduct.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(requestDTO)))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", equalTo(testProduct.getId().intValue())))
                .andExpect(jsonPath("$.code", equalTo("PROD001_UPD")))
                .andExpect(jsonPath("$.name", equalTo("Updated Product")))
                .andExpect(jsonPath("$.unitPrice", equalTo(200.00)));
    }

    @Test
    @DisplayName("PUT /api/products/{id} - Should return 404 for non-existent product")
    void testUpdateProductNotFound() throws Exception {
        ProductRequestDTO requestDTO = ProductRequestDTO.builder()
                .code("PROD999")
                .name("Non-existent")
                .unitPrice(new BigDecimal("100.00"))
                .build();

        mockMvc.perform(put("/api/products/999")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(requestDTO)))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", equalTo(404)));
    }

    @Test
    @DisplayName("DELETE /api/products/{id} - Should delete product")
    void testDeleteProduct() throws Exception {
        mockMvc.perform(delete("/api/products/{id}", testProduct.getId())
                .contentType(MediaType.APPLICATION_JSON))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(status().isNoContent());

        // Verify product is deleted
        mockMvc.perform(get("/api/products/{id}", testProduct.getId()))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("DELETE /api/products/{id} - Should return 404 for non-existent product")
    void testDeleteProductNotFound() throws Exception {
        mockMvc.perform(delete("/api/products/999")
                .contentType(MediaType.APPLICATION_JSON))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", equalTo(404)));
    }

    @Test
    @DisplayName("GET /api/products/suggest - Should return production suggestion")
    void testSuggestProduction() throws Exception {
        // Setup test data
        RawMaterial material = new RawMaterial();
        material.setCode("MAT001");
        material.setName("Material A");
        material.setStockQuantity(new BigDecimal("100"));
        rawMaterialRepository.save(material);

        mockMvc.perform(get("/api/products/suggest")
                .contentType(MediaType.APPLICATION_JSON))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.production", notNullValue()))
                .andExpect(jsonPath("$.totalValue", notNullValue()));
    }

    @Test
    @DisplayName("POST /api/products - Should handle validation errors properly")
    void testCreateProductMissingName() throws Exception {
        ProductRequestDTO requestDTO = ProductRequestDTO.builder()
                .code("PROD003")
                .name("")  // Empty name
                .unitPrice(new BigDecimal("100.00"))
                .build();

        mockMvc.perform(post("/api/products")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(requestDTO)))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", equalTo(400)))
                .andExpect(jsonPath("$.message", containsString("Validation failed")))
                .andExpect(jsonPath("$.errors.name", notNullValue()));
    }
}
