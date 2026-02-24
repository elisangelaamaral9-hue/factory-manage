package com.gupy.platform.production.mapper;

import com.gupy.platform.production.domain.Product;
import com.gupy.platform.production.domain.RawMaterial;
import com.gupy.platform.production.dto.ProductRequestDTO;
import com.gupy.platform.production.dto.ProductResponseDTO;
import com.gupy.platform.production.dto.RawMaterialRequestDTO;
import com.gupy.platform.production.dto.RawMaterialResponseDTO;
import org.springframework.stereotype.Component;

/**
 * Mapper component for converting between entity and DTO objects.
 * Centralizes all conversion logic for better maintainability.
 */
@Component
public class ProductMapper {

    /**
     * Convert Product entity to ProductResponseDTO.
     *
     * @param product the product entity
     * @return the DTO
     */
    public ProductResponseDTO toDTO(Product product) {
        if (product == null) {
            return null;
        }

        return ProductResponseDTO.builder()
                .id(product.getId())
                .code(product.getCode())
                .name(product.getName())
                .unitPrice(product.getUnitPrice())
                .build();
    }

    /**
     * Convert ProductRequestDTO to Product entity.
     *
     * @param requestDTO the DTO
     * @return the entity
     */
    public Product toEntity(ProductRequestDTO requestDTO) {
        if (requestDTO == null) {
            return null;
        }

        Product product = new Product();
        product.setCode(requestDTO.getCode());
        product.setName(requestDTO.getName());
        product.setUnitPrice(requestDTO.getUnitPrice());

        return product;
    }

    /**
     * Update Product entity from ProductRequestDTO.
     *
     * @param requestDTO the DTO
     * @param product the entity to update
     */
    public void updateEntity(ProductRequestDTO requestDTO, Product product) {
        if (requestDTO == null || product == null) {
            return;
        }

        product.setCode(requestDTO.getCode());
        product.setName(requestDTO.getName());
        product.setUnitPrice(requestDTO.getUnitPrice());
    }

    /**
     * Convert RawMaterial entity to RawMaterialResponseDTO.
     *
     * @param rawMaterial the raw material entity
     * @return the DTO
     */
    public RawMaterialResponseDTO toDTO(RawMaterial rawMaterial) {
        if (rawMaterial == null) {
            return null;
        }

        return RawMaterialResponseDTO.builder()
                .id(rawMaterial.getId())
                .code(rawMaterial.getCode())
                .name(rawMaterial.getName())
                .stockQuantity(rawMaterial.getStockQuantity())
                .build();
    }

    /**
     * Convert RawMaterialRequestDTO to RawMaterial entity.
     *
     * @param requestDTO the DTO
     * @return the entity
     */
    public RawMaterial toEntity(RawMaterialRequestDTO requestDTO) {
        if (requestDTO == null) {
            return null;
        }

        RawMaterial rawMaterial = new RawMaterial();
        rawMaterial.setCode(requestDTO.getCode());
        rawMaterial.setName(requestDTO.getName());
        rawMaterial.setStockQuantity(requestDTO.getStockQuantity());

        return rawMaterial;
    }

    /**
     * Update RawMaterial entity from RawMaterialRequestDTO.
     *
     * @param requestDTO the DTO
     * @param rawMaterial the entity to update
     */
    public void updateEntity(RawMaterialRequestDTO requestDTO, RawMaterial rawMaterial) {
        if (requestDTO == null || rawMaterial == null) {
            return;
        }

        rawMaterial.setCode(requestDTO.getCode());
        rawMaterial.setName(requestDTO.getName());
        rawMaterial.setStockQuantity(requestDTO.getStockQuantity());
    }
}
