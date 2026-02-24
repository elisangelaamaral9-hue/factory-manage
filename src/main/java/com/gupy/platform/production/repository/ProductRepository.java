package com.gupy.platform.production.repository;

import com.gupy.platform.production.domain.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository for Product entity.
 * Provides CRUD operations and custom queries for Product management.
 */
@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
}
