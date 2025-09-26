// modules/product/controller/AdminCategoryController.java
package com.example.admin.modules.product.controller;

import com.example.admin.common.api.ApiResponse;
import com.example.admin.modules.product.entity.ProductCategory;
import com.example.admin.modules.product.repo.ProductCategoryRepository;
import org.springframework.data.domain.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@RequestMapping("/api/admin/categories")
@PreAuthorize("hasAnyAuthority('admin','super_admin')")
public class AdminCategoryController {
    private final ProductCategoryRepository repo;
    public AdminCategoryController(ProductCategoryRepository r){ this.repo=r; }

    @GetMapping
    public ApiResponse<Page<ProductCategory>> page(@RequestParam(defaultValue = "1") int page,
                                                   @RequestParam(defaultValue = "20") int size,
                                                   @RequestParam(required=false) String q,
                                                   @RequestParam(required=false, name="active") Boolean active,
                                                   @RequestParam(required=false, name="sort") String sort){
        Sort s = Sort.by("id").descending();
        if (sort!=null && !sort.trim().isEmpty()){
            String[] parts = sort.split(",");
            s = parts.length>1 && "asc".equalsIgnoreCase(parts[1]) ? Sort.by(parts[0]).ascending() : Sort.by(parts[0]).descending();
        }
        Pageable p = PageRequest.of(Math.max(0,page-1), size, s);
        org.springframework.data.jpa.domain.Specification<ProductCategory> spec = (root, cq, cb) -> {
            java.util.List<javax.persistence.criteria.Predicate> ps = new java.util.ArrayList<>();
            ps.add(cb.equal(root.get("is_deleted"), false));
            if (active!=null) ps.add(cb.equal(root.get("is_active"), active));
            if (q!=null && !q.trim().isEmpty()){
                String like = "%"+q.trim()+"%";
                ps.add(cb.or(cb.like(root.get("name"), like), cb.like(root.get("slug"), like)));
            }
            return cb.and(ps.toArray(new javax.persistence.criteria.Predicate[0]));
        };
        return ApiResponse.ok(repo.findAll(spec, p));
    }

    @PostMapping
    public ApiResponse<ProductCategory> create(@Valid @RequestBody ProductCategory c){
        return ApiResponse.ok(repo.save(c));
    }

    @PutMapping("/{id}")
    public ApiResponse<ProductCategory> update(@PathVariable Integer id, @Valid @RequestBody ProductCategory upd){
        ProductCategory db = repo.findById(id).orElseThrow(()->new IllegalArgumentException("类目不存在"));
        upd.setId(db.getId());
        return ApiResponse.ok(repo.save(upd));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<?> delete(@PathVariable Integer id){
        ProductCategory c = repo.findById(id).orElse(null);
        if (c!=null){ c.setIs_deleted(true); repo.save(c); }
        return ApiResponse.ok(null);
    }

    @GetMapping("/trash")
    public ApiResponse<Page<ProductCategory>> trash(@RequestParam(defaultValue = "1") int page,
                                                    @RequestParam(defaultValue = "20") int size){
        Pageable p = PageRequest.of(Math.max(0,page-1), size, Sort.by("id").descending());
        org.springframework.data.jpa.domain.Specification<ProductCategory> spec = (root, cq, cb) -> cb.equal(root.get("is_deleted"), true);
        return ApiResponse.ok(repo.findAll(spec, p));
    }

    @PutMapping("/{id}/restore")
    public ApiResponse<?> restore(@PathVariable Integer id){
        ProductCategory c = repo.findById(id).orElseThrow(()->new IllegalArgumentException("记录不存在"));
        c.setIs_deleted(false); repo.save(c); return ApiResponse.ok(null);
    }

    @DeleteMapping("/{id}/purge")
    public ApiResponse<?> purge(@PathVariable Integer id){ repo.deleteById(id); return ApiResponse.ok(null); }

    @PutMapping("/batch/status")
    public ApiResponse<?> batchStatus(@RequestBody java.util.List<Integer> ids, @RequestParam("active") boolean active){
        java.util.List<ProductCategory> list = repo.findAllById(ids);
        for (ProductCategory c: list){ c.setIs_active(active); }
        repo.saveAll(list);
        return ApiResponse.ok(null);
    }
}
