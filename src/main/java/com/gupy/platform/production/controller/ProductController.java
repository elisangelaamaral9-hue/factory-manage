package com.gupy.platform.production.controller;

import com.gupy.platform.production.constant.ApiConstants;
import com.gupy.platform.production.domain.Product;
import com.gupy.platform.production.dto.ProductRequestDTO;
import com.gupy.platform.production.dto.ProductResponseDTO;
import com.gupy.platform.production.dto.ProductionSuggestionDTO;
import com.gupy.platform.production.exception.ResourceNotFoundException;
import com.gupy.platform.production.mapper.ProductMapper;
import com.gupy.platform.production.repository.ProductRepository;
import com.gupy.platform.production.service.ProductionService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * REST Controller for Product operations.
 * Provides endpoints for CRUD operations on products and production suggestions.
 */
@RestController
@RequestMapping(ApiConstants.API_PRODUCTS_PATH)
public class ProductController {

    private static final Logger logger = LoggerFactory.getLogger(ProductController.class);

    private final ProductRepository productRepository;
    private final ProductionService productionService;
    private final ProductMapper productMapper;

    public ProductController(ProductRepository productRepository,
                             ProductionService productionService,
                             ProductMapper productMapper) {
        this.productRepository = productRepository;
        this.productionService = productionService;
        this.productMapper = productMapper;
    }

    /**
     * Get all products.
     *
     * @return list of all products
     */
    @GetMapping
    public ResponseEntity<List<ProductResponseDTO>> getAllProducts() {
        logger.debug("Fetching all products");
        List<ProductResponseDTO> products = productRepository.findAll()
                .stream()
                .map(productMapper::toDTO)
                .collect(Collectors.toList());
        logger.info(ApiConstants.PRODUCTS_FETCHED, products.size());
        return ResponseEntity.ok(products);
    }

    /**
     * Get a specific product by ID.
     *
     * @param id the product ID
     * @return the product if found, 404 otherwise
     */
    @GetMapping("/{id}")
    public ResponseEntity<ProductResponseDTO> getProductById(@PathVariable Long id) {
        logger.debug("Fetching product with ID: {}", id);
        Product product = productRepository.findById(id)
                .orElseThrow(() -> {
                    logger.warn(ApiConstants.PRODUCT_NOT_FOUND, id);
                    return new ResourceNotFoundException(
                            String.format(ApiConstants.RESOURCE_NOT_FOUND_MSG, "Product", id)
                    );
                });
        logger.info(ApiConstants.PRODUCT_FETCHED, id);
        return ResponseEntity.ok(productMapper.toDTO(product));
    }

    /**
     * Create a new product.
     *
     * @param requestDTO the product data to create
     * @return the created product with 201 status
     */
    @PostMapping
    public ResponseEntity<ProductResponseDTO> createProduct(@Valid @RequestBody ProductRequestDTO requestDTO) {
        logger.info("Creating new product: {}", requestDTO.getName());
        
        Product product = productMapper.toEntity(requestDTO);
        Product savedProduct = productRepository.save(product);
        logger.info(ApiConstants.PRODUCT_CREATED, savedProduct.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(productMapper.toDTO(savedProduct));
    }

    /**
     * Update an existing product.
     *
     * @param id the product ID
     * @param requestDTO the updated product data
     * @return the updated product or 404 if not found
     */
    @PutMapping("/{id}")
    public ResponseEntity<ProductResponseDTO> updateProduct(@PathVariable Long id,
                                                             @Valid @RequestBody ProductRequestDTO requestDTO) {
        logger.info("Updating product with ID: {}", id);
        
        Product product = productRepository.findById(id)
                .orElseThrow(() -> {
                    logger.warn(ApiConstants.PRODUCT_NOT_FOUND, id);
                    return new ResourceNotFoundException(
                            String.format(ApiConstants.RESOURCE_NOT_FOUND_MSG, "Product", id)
                    );
                });
        
        productMapper.updateEntity(requestDTO, product);
        Product updatedProduct = productRepository.save(product);
        logger.info(ApiConstants.PRODUCT_UPDATED, id);
        return ResponseEntity.ok(productMapper.toDTO(updatedProduct));
    }

    /**
     * Delete a product by ID.
     *
     * @param id the product ID
     * @return 204 No Content if successful, 404 if not found
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        logger.info("Deleting product with ID: {}", id);
        
        if (!productRepository.existsById(id)) {
            logger.warn(ApiConstants.PRODUCT_NOT_FOUND, id);
            throw new ResourceNotFoundException(
                    String.format(ApiConstants.RESOURCE_NOT_FOUND_MSG, "Product", id)
            );
        }
        
        productRepository.deleteById(id);
        logger.info(ApiConstants.PRODUCT_DELETED, id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Get production suggestions based on current products and raw materials.
     *
     * @return production suggestion with optimal plan
     */
    @GetMapping(ApiConstants.SUGGEST_ENDPOINT)
    public ResponseEntity<ProductionSuggestionDTO> suggestProduction() {
        logger.info(ApiConstants.PRODUCTION_SUGGESTION_REQUESTED);
        ProductionSuggestionDTO suggestion = productionService.suggestProduction();
        logger.info(ApiConstants.PRODUCTION_SUGGESTION_COMPLETED);
        return ResponseEntity.ok(suggestion);
    }

}
