package com.codewalnut.search.repository;

import com.codewalnut.search.dto.ProductDto;
import com.codewalnut.search.model.Category;
import com.codewalnut.search.model.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProductRepository extends JpaRepository<Product, String> {

    @Query("""
            SELECT new com.codewalnut.search.dto.ProductDto(p.id, p.name, p.category, p.priceCents)
            FROM Product p
            WHERE p.active = true
              AND (:category IS NULL OR p.category = :category)
              AND (:prefix IS NULL OR p.nameKey LIKE CONCAT(:prefix, '%') ESCAPE '\\')
            ORDER BY p.nameKey ASC, p.id ASC
            """)
    Page<ProductDto> searchActive(
            @Param("prefix") String escapedLowercasePrefix,
            @Param("category") Category category,
            Pageable pageable
    );
}

