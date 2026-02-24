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

        // Ideal: repository method com JOIN FETCH pra evitar lazy em composition/rawMaterial.
        // Se você não tiver, ainda funciona, mas pode dar N+1 queries e/ou lazy em casos específicos.
        List<Product> products = productRepository.findAll();
        products.sort(Comparator.comparing(Product::getUnitPrice, Comparator.nullsLast(Comparator.naturalOrder())).reversed());
        logger.debug("Found {} products, sorted by unit price", products.size());

        Map<Long, BigDecimal> stock = new HashMap<>();
        for (RawMaterial rm : rawMaterialRepository.findAll()) {
            if (rm.getId() == null) continue;

            BigDecimal qty = rm.getStockQuantity();
            stock.put(rm.getId(), qty != null ? qty : BigDecimal.ZERO);
        }
        logger.debug("Loaded stock for {} raw materials", stock.size());

        Map<String, Long> result = new LinkedHashMap<>();
        BigDecimal total = BigDecimal.ZERO;

        for (Product product : products) {
            if (product == null) continue;

            long maxUnits = calculateMaxUnits(product, stock);
            if (maxUnits <= 0) continue;

            String productName = (product.getName() != null && !product.getName().isBlank())
                    ? product.getName()
                    : "Product#" + product.getId();

            result.put(productName, maxUnits);

            BigDecimal unitPrice = product.getUnitPrice() != null ? product.getUnitPrice() : BigDecimal.ZERO;
            total = total.add(unitPrice.multiply(BigDecimal.valueOf(maxUnits)));

            logger.debug("Scheduled production: {} units of product '{}'", maxUnits, productName);

            // Atualiza estoque
            List<ProductComposition> composition = product.getComposition();
            if (composition == null) continue;

            for (ProductComposition pc : composition) {
                if (pc == null || pc.getRawMaterial() == null || pc.getRawMaterial().getId() == null) continue;

                BigDecimal perUnit = pc.getQuantityPerUnit();
                if (perUnit == null || perUnit.compareTo(BigDecimal.ZERO) <= 0) continue;

                BigDecimal used = perUnit.multiply(BigDecimal.valueOf(maxUnits));
                Long rmId = pc.getRawMaterial().getId();

                BigDecimal current = stock.getOrDefault(rmId, BigDecimal.ZERO);
                stock.put(rmId, current.subtract(used));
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
     */
    private long calculateMaxUnits(Product product, Map<Long, BigDecimal> stock) {
        List<ProductComposition> composition = product.getComposition();
        if (composition == null || composition.isEmpty()) {
            logger.warn("Product '{}' has no composition defined", product.getName());
            return 0;
        }

        BigDecimal min = null;

        for (ProductComposition pc : composition) {
            if (pc == null || pc.getRawMaterial() == null || pc.getRawMaterial().getId() == null) {
                continue;
            }

            BigDecimal perUnit = pc.getQuantityPerUnit();
            if (perUnit == null || perUnit.compareTo(BigDecimal.ZERO) <= 0) {
                logger.warn("Invalid quantityPerUnit for product '{}'. Value={}", product.getName(), perUnit);
                continue;
            }

            BigDecimal available = stock.getOrDefault(pc.getRawMaterial().getId(), BigDecimal.ZERO);

            BigDecimal possible = available.divide(perUnit, 10, RoundingMode.DOWN);
            if (min == null || possible.compareTo(min) < 0) {
                min = possible;
            }
        }

        return (min == null) ? 0 : min.longValue();
    }
}