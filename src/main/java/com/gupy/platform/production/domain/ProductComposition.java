package com.gupy.platform.production.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;

/**
 * ProductComposition entity representing the relationship between Product and RawMaterial.
 * Specifies the quantity of raw material required per unit of product.
 */
@Entity
@Getter
@Setter
public class ProductComposition {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @ManyToOne(optional = false)
    @JoinColumn(name = "raw_material_id", nullable = false)
    private RawMaterial rawMaterial;

    @NotNull(message = "Quantity per unit cannot be null")
    @DecimalMin(value = "0.01", message = "Quantity per unit must be greater than 0")
    private BigDecimal quantityPerUnit;
}
