package com.gupy.platform.production.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Map;

/**
 * DTO for production suggestion response.
 * Contains the suggested products with quantities and total production value.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductionSuggestionDTO {

    /**
     * Map of product names to suggested quantities to produce
     */
    private Map<String, Long> production;

    /**
     * Total value of suggested production
     */
    private BigDecimal totalValue;
}
