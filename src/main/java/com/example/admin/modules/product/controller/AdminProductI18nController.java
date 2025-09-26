package com.example.admin.modules.product.controller;

import com.example.admin.common.api.ApiResponse;
import com.example.admin.modules.product.entity.Product;
import com.example.admin.modules.product.entity.ProductI18n;
import com.example.admin.modules.product.entity.ProductI18nDocument;
import com.example.admin.modules.product.repo.ProductI18nRepository;
import com.example.admin.modules.product.repo.ProductRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/admin/products")
@PreAuthorize("hasAnyAuthority('admin','super_admin')")
public class AdminProductI18nController {
    private final ProductRepository productRepo;
    private final ProductI18nRepository i18nRepo;

    public AdminProductI18nController(ProductRepository productRepo, ProductI18nRepository i18nRepo) {
        this.productRepo = productRepo;
        this.i18nRepo = i18nRepo;
    }

    @GetMapping("/{id}/i18n")
    public ApiResponse<ProductI18n> getI18n(@PathVariable("id") Integer id,
                                            @RequestParam("lang") String lang) {
        Product p = productRepo.findById(id).orElseThrow(() -> new IllegalArgumentException("产品不存在"));
        ProductI18n entity = i18nRepo.findByProductIdAndLang(p.getId(), lang).orElse(null);
        if (entity != null && entity.getDocuments() == null) {
            entity.setDocuments(new ArrayList<>());
        }
        return ApiResponse.ok(entity);
    }

    @PutMapping("/{id}/i18n")
    public ApiResponse<ProductI18n> upsertI18n(@PathVariable("id") Integer id,
                                               @RequestParam("lang") String lang,
                                               @Valid @RequestBody ProductI18n body) {
        Product p = productRepo.findById(id).orElseThrow(() -> new IllegalArgumentException("产品不存在"));
        ProductI18n entity = i18nRepo.findByProductIdAndLang(p.getId(), lang).orElseGet(ProductI18n::new);
        entity.setProductId(p.getId());
        entity.setLang(lang);
        entity.setName(body.getName());
        entity.setShort_description(body.getShort_description());
        entity.setDescription(body.getDescription());
        entity.setDetailed_description(body.getDetailed_description());
        entity.setSeo_title(body.getSeo_title());
        entity.setSeo_description(body.getSeo_description());
        List<ProductI18nDocument> docs = body.getDocuments() == null
                ? new ArrayList<>()
                : new ArrayList<>(body.getDocuments());
        entity.setDocuments(docs);
        Timestamp now = Timestamp.from(Instant.now());
        if (entity.getId() == null) entity.setCreated_at(now);
        entity.setUpdated_at(now);
        return ApiResponse.ok(i18nRepo.save(entity));
    }
}
