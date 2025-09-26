// modules/product/repo/ProductCategoryRepository.java
package com.example.admin.modules.product.repo;

import com.example.admin.modules.product.entity.ProductCategory;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.util.*;

public interface ProductCategoryRepository extends JpaRepository<ProductCategory, Integer>, JpaSpecificationExecutor<ProductCategory> {
    @Query("select c from ProductCategory c where c.is_active = true and c.is_deleted = false order by c.sort_order asc, c.id asc")
    List<ProductCategory> findActiveOrdered();

    Optional<ProductCategory> findBySlug(String slug);
}
