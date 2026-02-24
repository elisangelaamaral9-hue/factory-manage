package com.gupy.platform.production.controller;

import com.gupy.platform.production.constant.ApiConstants;
import com.gupy.platform.production.domain.RawMaterial;
import com.gupy.platform.production.dto.RawMaterialRequestDTO;
import com.gupy.platform.production.dto.RawMaterialResponseDTO;
import com.gupy.platform.production.repository.RawMaterialRepository;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * REST Controller for RawMaterial operations.
 * Provides endpoints for CRUD operations on raw materials.
 */
@RestController
@RequestMapping(ApiConstants.API_RAW_MATERIALS_PATH)
public class RawMaterialController {

    private static final Logger logger = LoggerFactory.getLogger(RawMaterialController.class);

    private final RawMaterialRepository rawMaterialRepository;

    public RawMaterialController(RawMaterialRepository rawMaterialRepository) {
        this.rawMaterialRepository = rawMaterialRepository;
    }

    /**
     * Get all raw materials.
     *
     * @return list of all raw materials
     */
    @GetMapping
    public ResponseEntity<List<RawMaterialResponseDTO>> getAllRawMaterials() {
        logger.debug("Fetching all raw materials");
        List<RawMaterialResponseDTO> materials = rawMaterialRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        logger.info("Found {} raw materials", materials.size());
        return ResponseEntity.ok(materials);
    }

    /**
     * Get a specific raw material by ID.
     *
     * @param id the raw material ID
     * @return the raw material if found, 404 otherwise
     */
    @GetMapping("/{id}")
    public ResponseEntity<RawMaterialResponseDTO> getRawMaterialById(@PathVariable Long id) {
        logger.debug("Fetching raw material with ID: {}", id);
        return rawMaterialRepository.findById(id)
                .map(material -> {
                    logger.info("Raw material found: {}", id);
                    return ResponseEntity.ok(convertToDTO(material));
                })
                .orElseGet(() -> {
                    logger.warn("Raw material not found: {}", id);
                    return ResponseEntity.notFound().build();
                });
    }

    /**
     * Create a new raw material.
     *
     * @param requestDTO the raw material data to create
     * @return the created raw material with 201 status
     */
    @PostMapping
    public ResponseEntity<RawMaterialResponseDTO> createRawMaterial(@Valid @RequestBody RawMaterialRequestDTO requestDTO) {
        logger.info("Creating new raw material: {}", requestDTO.getName());
        
        RawMaterial material = new RawMaterial();
        material.setCode(requestDTO.getCode());
        material.setName(requestDTO.getName());
        material.setStockQuantity(requestDTO.getStockQuantity());
        
        RawMaterial savedMaterial = rawMaterialRepository.save(material);
        logger.info("Raw material created successfully with ID: {}", savedMaterial.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(convertToDTO(savedMaterial));
    }

    /**
     * Update an existing raw material.
     *
     * @param id the raw material ID
     * @param requestDTO the updated raw material data
     * @return the updated raw material or 404 if not found
     */
    @PutMapping("/{id}")
    public ResponseEntity<RawMaterialResponseDTO> updateRawMaterial(@PathVariable Long id,
                                                                     @Valid @RequestBody RawMaterialRequestDTO requestDTO) {
        logger.info("Updating raw material with ID: {}", id);
        
        return rawMaterialRepository.findById(id)
                .map(material -> {
                    material.setCode(requestDTO.getCode());
                    material.setName(requestDTO.getName());
                    material.setStockQuantity(requestDTO.getStockQuantity());
                    
                    RawMaterial updatedMaterial = rawMaterialRepository.save(material);
                    logger.info("Raw material updated successfully: {}", id);
                    return ResponseEntity.ok(convertToDTO(updatedMaterial));
                })
                .orElseGet(() -> {
                    logger.warn("Raw material not found for update: {}", id);
                    return ResponseEntity.notFound().build();
                });
    }

    /**
     * Delete a raw material by ID.
     *
     * @param id the raw material ID
     * @return 204 No Content if successful, 404 if not found
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRawMaterial(@PathVariable Long id) {
        logger.info("Deleting raw material with ID: {}", id);
        
        if (rawMaterialRepository.existsById(id)) {
            rawMaterialRepository.deleteById(id);
            logger.info("Raw material deleted successfully: {}", id);
            return ResponseEntity.noContent().build();
        } else {
            logger.warn("Raw material not found for deletion: {}", id);
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Convert RawMaterial entity to RawMaterialResponseDTO.
     *
     * @param material the raw material entity
     * @return the DTO
     */
    private RawMaterialResponseDTO convertToDTO(RawMaterial material) {
        return RawMaterialResponseDTO.builder()
                .id(material.getId())
                .code(material.getCode())
                .name(material.getName())
                .stockQuantity(material.getStockQuantity())
                .build();
    }
}
