package com.gupy.platform.production.service;

import com.gupy.platform.production.domain.Product;
import com.gupy.platform.production.domain.ProductComposition;
import com.gupy.platform.production.domain.RawMaterial;
import com.gupy.platform.production.dto.ProductionSuggestionDTO;
import com.gupy.platform.production.repository.ProductRepository;
import com.gupy.platform.production.repository.RawMaterialRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("ProductionService Unit Tests")
class ProductionServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private RawMaterialRepository rawMaterialRepository;

    @InjectMocks
    private ProductionService productionService;

    private Product product1;
    private RawMaterial rawMaterial1;
    private ProductComposition composition1;

    @BeforeEach
    void setUp() {
        // Create raw material
        rawMaterial1 = new RawMaterial();
        rawMaterial1.setId(1L);
        rawMaterial1.setCode("MAT001");
        rawMaterial1.setName("Material A");
        rawMaterial1.setStockQuantity(new BigDecimal("100"));

        // Create product
        product1 = new Product();
        product1.setId(1L);
        product1.setCode("PROD001");
        product1.setName("Product A");
        product1.setUnitPrice(new BigDecimal("50.00"));
        product1.setComposition(new ArrayList<>());

        // Create composition
        composition1 = new ProductComposition();
        composition1.setId(1L);
        composition1.setProduct(product1);
        composition1.setRawMaterial(rawMaterial1);
        composition1.setQuantityPerUnit(new BigDecimal("2.5"));
        product1.getComposition().add(composition1);
    }

    @Test
    @DisplayName("Should suggest production when materials are available")
    void testSuggestProduction_WithAvailableMaterials() {
        // Arrange
        when(productRepository.findAll()).thenReturn(List.of(product1));
        when(rawMaterialRepository.findAll()).thenReturn(List.of(rawMaterial1));

        // Act
        ProductionSuggestionDTO result = productionService.suggestProduction();

        // Assert
        assertNotNull(result);
        assertNotNull(result.getProduction());
        assertTrue(result.getProduction().containsKey("Product A"));
        assertEquals(40L, result.getProduction().get("Product A")); // 100 / 2.5 = 40
        assertEquals(new BigDecimal("2000.00"), result.getTotalValue()); // 40 * 50
    }

    @Test
    @DisplayName("Should return empty production when no products exist")
    void testSuggestProduction_NoProducts() {
        // Arrange
        when(productRepository.findAll()).thenReturn(new ArrayList<>());
        when(rawMaterialRepository.findAll()).thenReturn(new ArrayList<>());

        // Act
        ProductionSuggestionDTO result = productionService.suggestProduction();

        // Assert
        assertNotNull(result);
        assertTrue(result.getProduction().isEmpty());
        assertEquals(BigDecimal.ZERO, result.getTotalValue());
    }

    @Test
    @DisplayName("Should return zero production when insufficient materials")
    void testSuggestProduction_InsufficientMaterials() {
        // Arrange
        rawMaterial1.setStockQuantity(new BigDecimal("1")); // Less than required 2.5
        when(productRepository.findAll()).thenReturn(List.of(product1));
        when(rawMaterialRepository.findAll()).thenReturn(List.of(rawMaterial1));

        // Act
        ProductionSuggestionDTO result = productionService.suggestProduction();

        // Assert
        assertNotNull(result);
        assertTrue(result.getProduction().isEmpty()); // Can't produce any units
        assertEquals(BigDecimal.ZERO, result.getTotalValue());
    }

    @Test
    @DisplayName("Should prioritize products with higher unit price")
    void testSuggestProduction_PriorityByPrice() {
        // Arrange
        Product product2 = new Product();
        product2.setId(2L);
        product2.setCode("PROD002");
        product2.setName("Product B");
        product2.setUnitPrice(new BigDecimal("100.00")); // Higher price
        product2.setComposition(new ArrayList<>());

        ProductComposition composition2 = new ProductComposition();
        composition2.setId(2L);
        composition2.setProduct(product2);
        composition2.setRawMaterial(rawMaterial1);
        composition2.setQuantityPerUnit(new BigDecimal("5.0"));
        product2.getComposition().add(composition2);

        // Product B will be processed first (higher price)
        when(productRepository.findAll()).thenReturn(List.of(product1, product2));
        when(rawMaterialRepository.findAll()).thenReturn(List.of(rawMaterial1));

        // Act
        ProductionSuggestionDTO result = productionService.suggestProduction();

        // Assert
        assertNotNull(result);
        // Product B (100.00) should be prioritized: 100 / 5 = 20 units -> leaves 0 for Product A
        assertTrue(result.getProduction().containsKey("Product B"));
        assertEquals(20L, result.getProduction().get("Product B"));
        assertFalse(result.getProduction().containsKey("Product A")); // No material left
    }

    @Test
    @DisplayName("Should handle products with no composition")
    void testSuggestProduction_ProductWithoutComposition() {
        // Arrange
        Product productNoComposition = new Product();
        productNoComposition.setId(2L);
        productNoComposition.setCode("PROD002");
        productNoComposition.setName("Product B");
        productNoComposition.setUnitPrice(new BigDecimal("75.00"));
        productNoComposition.setComposition(new ArrayList<>()); // Empty composition

        when(productRepository.findAll()).thenReturn(List.of(productNoComposition));
        when(rawMaterialRepository.findAll()).thenReturn(List.of(rawMaterial1));

        // Act
        ProductionSuggestionDTO result = productionService.suggestProduction();

        // Assert
        assertNotNull(result);
        assertTrue(result.getProduction().isEmpty()); // Should skip product without composition
        assertEquals(BigDecimal.ZERO, result.getTotalValue());
    }
}
