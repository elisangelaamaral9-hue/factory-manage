package com.gupy.platform.production.mapper;

import com.gupy.platform.production.domain.Product;
import com.gupy.platform.production.domain.RawMaterial;
import com.gupy.platform.production.dto.ProductRequestDTO;
import com.gupy.platform.production.dto.ProductResponseDTO;
import com.gupy.platform.production.dto.RawMaterialRequestDTO;
import com.gupy.platform.production.dto.RawMaterialResponseDTO;
import org.springframework.stereotype.Component;

@Component
public class ProductMapper {

    public ProductResponseDTO toDTO(Product product) {
        if (product == null) return null;

        return ProductResponseDTO.builder()
                .id(product.getId())
                .code(product.getCode())
                .name(product.getName())
                .unitPrice(product.getUnitPrice())
                .build();
    }

    public Product toEntity(ProductRequestDTO requestDTO) {
        if (requestDTO == null) return null;

        Product product = new Product();
        product.setCode(normalize(requestDTO.getCode()));
        product.setName(normalize(requestDTO.getName()));
        product.setUnitPrice(requestDTO.getUnitPrice());
        return product;
    }

    public void updateEntity(ProductRequestDTO requestDTO, Product product) {
        if (requestDTO == null || product == null) return;

        // Evita sobrescrever com null (muito comum em PUT/PATCH mal usado)
        if (requestDTO.getCode() != null) product.setCode(normalize(requestDTO.getCode()));
        if (requestDTO.getName() != null) product.setName(normalize(requestDTO.getName()));
        if (requestDTO.getUnitPrice() != null) product.setUnitPrice(requestDTO.getUnitPrice());
    }

    public RawMaterialResponseDTO toDTO(RawMaterial rawMaterial) {
        if (rawMaterial == null) return null;

        return RawMaterialResponseDTO.builder()
                .id(rawMaterial.getId())
                .code(rawMaterial.getCode())
                .name(rawMaterial.getName())
                .stockQuantity(rawMaterial.getStockQuantity())
                .build();
    }

    public RawMaterial toEntity(RawMaterialRequestDTO requestDTO) {
        if (requestDTO == null) return null;

        RawMaterial rawMaterial = new RawMaterial();
        rawMaterial.setCode(normalize(requestDTO.getCode()));
        rawMaterial.setName(normalize(requestDTO.getName()));
        rawMaterial.setStockQuantity(requestDTO.getStockQuantity());
        return rawMaterial;
    }

    public void updateEntity(RawMaterialRequestDTO requestDTO, RawMaterial rawMaterial) {
        if (requestDTO == null || rawMaterial == null) return;

        if (requestDTO.getCode() != null) rawMaterial.setCode(normalize(requestDTO.getCode()));
        if (requestDTO.getName() != null) rawMaterial.setName(normalize(requestDTO.getName()));
        if (requestDTO.getStockQuantity() != null) rawMaterial.setStockQuantity(requestDTO.getStockQuantity());
    }

    private String normalize(String value) {
        return value == null ? null : value.trim();
    }
}