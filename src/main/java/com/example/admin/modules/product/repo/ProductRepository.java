// modules/product/repo/ProductRepository.java
package com.example.admin.modules.product.repo;

import com.example.admin.modules.product.entity.Product;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.util.*;

public interface ProductRepository extends JpaRepository<Product, Integer>, JpaSpecificationExecutor<Product> {
    Optional<Product> findBySlug(String slug);

    @Query(
            value = "select p from Product p " +
                    "where p.is_active = true and p.is_deleted = false " +
                    "and (:categoryId is null or p.category_id = :categoryId) " +
                    "and (:featured is null or p.is_featured = :featured) " +
                    "order by p.sort_order asc, p.id asc",
            countQuery = "select count(p) from Product p " +
                    "where p.is_active = true and p.is_deleted = false " +
                    "and (:categoryId is null or p.category_id = :categoryId) " +
                    "and (:featured is null or p.is_featured = :featured)"
    )
    Page<Product> pageActive(@Param("categoryId") Integer categoryId,
                             @Param("featured") Boolean featured,
                             Pageable pageable);

    @Query("select p from Product p where p.is_active = true and p.is_deleted = false and p.category_id = :categoryId order by p.sort_order asc, p.id asc")
    List<Product> findTopByCategoryOrdered(@Param("categoryId") Integer categoryId, Pageable pageable);

    @Query("select p from Product p where p.is_active = true and p.is_deleted = false order by p.sort_order asc, p.id asc")
    List<Product> findTopOrdered(Pageable pageable);
}
