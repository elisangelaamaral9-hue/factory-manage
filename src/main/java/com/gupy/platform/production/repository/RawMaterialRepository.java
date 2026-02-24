package com.gupy.platform.production.repository;

import com.gupy.platform.production.domain.RawMaterial;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository for RawMaterial entity.
 * Provides CRUD operations and custom queries for RawMaterial management.
 */
@Repository
public interface RawMaterialRepository extends JpaRepository<RawMaterial, Long> {
}
