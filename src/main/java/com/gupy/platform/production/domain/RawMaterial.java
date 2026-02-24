package com.gupy.platform.production.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;

/**
 * RawMaterial entity representing a material used in product composition.
 * Tracks inventory of raw materials available for production.
 */
@Entity
@Getter
@Setter
public class RawMaterial {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "Code cannot be null")
    @NotBlank(message = "Code cannot be blank")
    @Column(unique = true, nullable = false)
    private String code;

    @NotNull(message = "Name cannot be null")
    @NotBlank(message = "Name cannot be blank")
    @Column(nullable = false)
    private String name;

    @NotNull(message = "Stock quantity cannot be null")
    @DecimalMin(value = "0", message = "Stock quantity cannot be negative")
    private BigDecimal stockQuantity;
}
