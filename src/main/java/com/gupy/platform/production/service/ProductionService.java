package com.gupy.platform.production.service;

import com.gupy.platform.production.domain.Product;
import com.gupy.platform.production.domain.ProductComposition;
import com.gupy.platform.production.domain.RawMaterial;
import com.gupy.platform.production.dto.ProductionSuggestionDTO;
import com.gupy.platform.production.repository.ProductRepository;
import com.gupy.platform.production.repository.RawMaterialRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

@Service
public class ProductionService {

    private static final Logger logger = LoggerFactory.getLogger(ProductionService.class);

    private final ProductRepository productRepository;
    private final RawMaterialRepository rawMaterialRepository;

    public ProductionService(ProductRepository productRepository,
                             RawMaterialRepository rawMaterialRepository) {
        this.productRepository = productRepository;
        this.rawMaterialRepository = rawMaterialRepository;
    }

    /**
     * Suggests optimal production plan based on product unit price and available raw materials.
     * Products with higher unit prices are prioritized.
     *
     * @return ProductionSuggestionDTO containing suggested products with quantities and total production value
     */
    @Transactional(readOnly = true)
    public ProductionSuggestionDTO suggestProduction() {
        logger.info("Starting production suggestion calculation");
        
        List<Product> products = productRepository.findAll();
        products.sort(Comparator.comparing(Product::getUnitPrice).reversed());
        logger.debug("Found {} products, sorted by unit price", products.size());

        Map<Long, BigDecimal> stock = new HashMap<>();
        for (RawMaterial rm : rawMaterialRepository.findAll()) {
            stock.put(rm.getId(), rm.getStockQuantity());
        }
        logger.debug("Loaded stock for {} raw materials", stock.size());

        Map<String, Long> result = new LinkedHashMap<>();
        BigDecimal total = BigDecimal.ZERO;

        for (Product product : products) {
            long maxUnits = calculateMaxUnits(product, stock);
            if (maxUnits > 0) {
                result.put(product.getName(), maxUnits);
                total = total.add(product.getUnitPrice().multiply(BigDecimal.valueOf(maxUnits)));
                logger.debug("Scheduled production: {} units of product '{}'", maxUnits, product.getName());

                for (ProductComposition pc : product.getComposition()) {
                    BigDecimal used = pc.getQuantityPerUnit().multiply(BigDecimal.valueOf(maxUnits));
                    stock.put(pc.getRawMaterial().getId(),
                              stock.get(pc.getRawMaterial().getId()).subtract(used));
                }
            }
        }

        logger.info("Production suggestion completed. Total value: {}", total);
        return ProductionSuggestionDTO.builder()
                .production(result)
                .totalValue(total)
                .build();
    }

    /**
     * Calculates the maximum number of units that can be produced for a given product
     * based on available raw materials.
     *
     * @param product the product to check
     * @param stock map of raw material ID to available quantity
     * @return maximum units that can be produced
     */
    private long calculateMaxUnits(Product product, Map<Long, BigDecimal> stock) {
        if (product.getComposition() == null || product.getComposition().isEmpty()) {
            logger.warn("Product '{}' has no composition defined", product.getName());
            return 0;
        }

        BigDecimal min = null;

        for (ProductComposition pc : product.getComposition()) {
            BigDecimal available = stock.getOrDefault(pc.getRawMaterial().getId(), BigDecimal.ZERO);
            BigDecimal possible = available.divide(pc.getQuantityPerUnit(), 10, RoundingMode.DOWN);
            if (min == null || possible.compareTo(min) < 0) {
                min = possible;
            }
        }

        return min == null ? 0 : min.longValue();
    }
}
