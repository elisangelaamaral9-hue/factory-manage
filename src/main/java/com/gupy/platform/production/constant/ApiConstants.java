package com.gupy.platform.production.constant;

/**
 * Constants for the Production API.
 * Centralizes all magic strings used throughout the application.
 */
public class ApiConstants {

    // API Paths
    public static final String API_PREFIX = "/api";
    public static final String API_PRODUCTS_PATH = "/api/products";
    public static final String API_RAW_MATERIALS_PATH = "/api/raw-materials";
    public static final String SUGGEST_ENDPOINT = "/suggest";

    // Log Messages
    public static final String PRODUCT_CREATED = "Product created successfully with ID: {}";
    public static final String PRODUCT_UPDATED = "Product updated successfully: {}";
    public static final String PRODUCT_DELETED = "Product deleted successfully: {}";
    public static final String PRODUCT_NOT_FOUND = "Product not found: {}";
    public static final String PRODUCT_FETCHED = "Product found: {}";
    public static final String PRODUCTS_FETCHED = "Found {} products";

    public static final String RAW_MATERIAL_CREATED = "Raw material created successfully with ID: {}";
    public static final String RAW_MATERIAL_UPDATED = "Raw material updated successfully: {}";
    public static final String RAW_MATERIAL_DELETED = "Raw material deleted successfully: {}";
    public static final String RAW_MATERIAL_NOT_FOUND = "Raw material not found: {}";
    public static final String RAW_MATERIALS_FETCHED = "Found {} raw materials";

    public static final String PRODUCTION_SUGGESTION_REQUESTED = "Requesting production suggestion";
    public static final String PRODUCTION_SUGGESTION_COMPLETED = "Production suggestion completed successfully";

    // Error Messages
    public static final String VALIDATION_ERROR = "Validation failed";
    public static final String RESOURCE_NOT_FOUND_MSG = "{} not found with ID: {}";
    public static final String UNEXPECTED_ERROR = "An unexpected error occurred";

    private ApiConstants() {
        throw new AssertionError("Cannot instantiate ApiConstants");
    }
}
