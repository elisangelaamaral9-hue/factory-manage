package com.gupy.platform.production.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * DTO for creating or updating RawMaterial.
 * Includes validation constraints for input validation.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RawMaterialRequestDTO {

    @NotNull(message = "Code cannot be null")
    @NotBlank(message = "Code cannot be blank")
    private String code;

    @NotNull(message = "Name cannot be null")
    @NotBlank(message = "Name cannot be blank")
    private String name;

    @NotNull(message = "Stock quantity cannot be null")
    @DecimalMin(value = "0", message = "Stock quantity cannot be negative")
    private BigDecimal stockQuantity;
}
