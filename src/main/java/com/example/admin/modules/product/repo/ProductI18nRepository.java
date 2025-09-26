package com.example.admin.modules.product.repo;

import com.example.admin.modules.product.entity.ProductI18n;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ProductI18nRepository extends JpaRepository<ProductI18n, Integer> {
    Optional<ProductI18n> findByProductIdAndLang(Integer productId, String lang);
}
