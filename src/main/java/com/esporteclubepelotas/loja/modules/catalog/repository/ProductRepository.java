package com.esporteclubepelotas.loja.modules.catalog.repository;

import com.esporteclubepelotas.loja.modules.catalog.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, String> {

    @EntityGraph(attributePaths = {"category", "variants"})
    Optional<Product> findWithDetailsById(String id);

    @EntityGraph(attributePaths = {"category", "variants"})
    Optional<Product> findBySlugAndActiveTrue(String slug);

    boolean existsBySlug(String slug);

    @Query(value = "SELECT p.id FROM products p " +
            "WHERE (:activeMode = 'ALL' OR (:activeMode = 'ACTIVE' AND p.active = true) OR (:activeMode = 'INACTIVE' AND p.active = false)) " +
            "AND (:categoryId IS NULL OR p.category_id = :categoryId) " +
            "AND (:stockStatus = 'ALL' " +
            "OR (:stockStatus = 'IN_STOCK' AND EXISTS (SELECT 1 FROM product_variants v WHERE v.product_id = p.id AND (v.physical_stock - v.reserved_stock) > 0)) " +
            "OR (:stockStatus = 'LOW_STOCK' AND EXISTS (SELECT 1 FROM product_variants v WHERE v.product_id = p.id AND v.active = true AND (v.physical_stock - v.reserved_stock) <= v.min_stock)) " +
            "OR (:stockStatus = 'OUT_OF_STOCK' AND EXISTS (SELECT 1 FROM product_variants v WHERE v.product_id = p.id AND v.active = true AND (v.physical_stock - v.reserved_stock) <= 0))) " +
            "AND (:search IS NULL OR LOWER(p.name) LIKE LOWER(CONCAT('%', :search, '%')) " +
            "OR EXISTS (SELECT 1 FROM product_variants v WHERE v.product_id = p.id AND " +
            "(LOWER(v.sku) LIKE LOWER(CONCAT('%', :search, '%')) " +
            "OR LOWER(COALESCE(v.ean_barcode, '')) LIKE LOWER(CONCAT('%', :search, '%')))))",
            countQuery = "SELECT COUNT(p.id) FROM products p " +
                    "WHERE (:activeMode = 'ALL' OR (:activeMode = 'ACTIVE' AND p.active = true) OR (:activeMode = 'INACTIVE' AND p.active = false)) " +
                    "AND (:categoryId IS NULL OR p.category_id = :categoryId) " +
                    "AND (:stockStatus = 'ALL' " +
                    "OR (:stockStatus = 'IN_STOCK' AND EXISTS (SELECT 1 FROM product_variants v WHERE v.product_id = p.id AND (v.physical_stock - v.reserved_stock) > 0)) " +
                    "OR (:stockStatus = 'LOW_STOCK' AND EXISTS (SELECT 1 FROM product_variants v WHERE v.product_id = p.id AND v.active = true AND (v.physical_stock - v.reserved_stock) <= v.min_stock)) " +
                    "OR (:stockStatus = 'OUT_OF_STOCK' AND EXISTS (SELECT 1 FROM product_variants v WHERE v.product_id = p.id AND v.active = true AND (v.physical_stock - v.reserved_stock) <= 0))) " +
                    "AND (:search IS NULL OR LOWER(p.name) LIKE LOWER(CONCAT('%', :search, '%')) " +
                    "OR EXISTS (SELECT 1 FROM product_variants v WHERE v.product_id = p.id AND " +
                    "(LOWER(v.sku) LIKE LOWER(CONCAT('%', :search, '%')) " +
                    "OR LOWER(COALESCE(v.ean_barcode, '')) LIKE LOWER(CONCAT('%', :search, '%')))))",
            nativeQuery = true)
    Page<String> findFilteredProductIds(
            @Param("activeMode") String activeMode,
            @Param("categoryId") String categoryId,
            @Param("stockStatus") String stockStatus,
            @Param("search") String search,
            Pageable pageable
    );

    @EntityGraph(attributePaths = {"category", "variants"})
    java.util.List<Product> findAllByIdIn(java.util.Collection<String> ids);
}
