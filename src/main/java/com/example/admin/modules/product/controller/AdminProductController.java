// modules/product/controller/AdminProductController.java
package com.example.admin.modules.product.controller;

import com.example.admin.common.api.ApiResponse;
import com.example.admin.modules.product.entity.Product;
import com.example.admin.modules.product.repo.ProductRepository;
import org.springframework.data.domain.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@RequestMapping("/api/admin/products")
@PreAuthorize("hasAnyAuthority('admin','super_admin')")
public class AdminProductController {
    private final ProductRepository repo;
    public AdminProductController(ProductRepository r){ this.repo=r; }

    @GetMapping
    public ApiResponse<Page<Product>> page(@RequestParam(defaultValue="1") int page,
                                           @RequestParam(defaultValue="20") int size,
                                           @RequestParam(required=false) String q,
                                           @RequestParam(required=false, name="active") Boolean active,
                                           @RequestParam(required=false, name="featured") Boolean featured,
                                           @RequestParam(required=false, name="sort") String sort){
        Sort s = Sort.by("id").descending();
        if (sort!=null && !sort.trim().isEmpty()){
            String[] parts = sort.split(",");
            s = parts.length>1 && "asc".equalsIgnoreCase(parts[1]) ? Sort.by(parts[0]).ascending() : Sort.by(parts[0]).descending();
        }
        Pageable p = PageRequest.of(Math.max(0,page-1), size, s);
        org.springframework.data.jpa.domain.Specification<Product> spec = (root, cq, cb) -> {
            java.util.List<javax.persistence.criteria.Predicate> ps = new java.util.ArrayList<>();
            ps.add(cb.equal(root.get("is_deleted"), false));
            if (active!=null) ps.add(cb.equal(root.get("is_active"), active));
            if (featured!=null) ps.add(cb.equal(root.get("is_featured"), featured));
            if (q!=null && !q.trim().isEmpty()){
                String like = "%"+q.trim()+"%";
                ps.add(cb.or(cb.like(root.get("name"), like), cb.like(root.get("slug"), like)));
            }
            return cb.and(ps.toArray(new javax.persistence.criteria.Predicate[0]));
        };
        return ApiResponse.ok(repo.findAll(spec, p));
    }

    @PostMapping
    public ApiResponse<Product> create(@Valid @RequestBody Product prd){
        // 可做参数校验/slug 唯一性校验...
        return ApiResponse.ok(repo.save(prd));
    }

    @GetMapping("/check-slug")
    public ApiResponse<java.util.Map<String, Object>> checkSlug(@RequestParam("slug") String slug,
                                                                @RequestParam(value = "excludeId", required = false) Integer excludeId){
        boolean available = true;
        if (slug==null || slug.trim().isEmpty()){
            available = false;
        } else {
            java.util.Optional<Product> found = repo.findBySlug(slug.trim());
            if (found.isPresent()){
                if (excludeId==null || !found.get().getId().equals(excludeId)) available = false;
            }
        }
        java.util.Map<String, Object> resp = new java.util.HashMap<>();
        resp.put("slug", slug);
        resp.put("available", available);
        return ApiResponse.ok(resp);
    }

    @PutMapping("/{id}")
    public ApiResponse<Product> update(@PathVariable Integer id, @Valid @RequestBody Product upd){
        Product db = repo.findById(id).orElseThrow(()->new IllegalArgumentException("产品不存在"));
        upd.setId(db.getId());
        return ApiResponse.ok(repo.save(upd));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<?> delete(@PathVariable Integer id){
        Product db = repo.findById(id).orElse(null);
        if (db!=null){ db.setIs_deleted(true); repo.save(db); }
        return ApiResponse.ok(null);
    }

    @GetMapping("/trash")
    public ApiResponse<Page<Product>> trash(@RequestParam(defaultValue="1") int page,
                                            @RequestParam(defaultValue="20") int size){
        Pageable p = PageRequest.of(Math.max(0,page-1), size, Sort.by("id").descending());
        org.springframework.data.jpa.domain.Specification<Product> spec = (root, cq, cb) -> cb.equal(root.get("is_deleted"), true);
        return ApiResponse.ok(repo.findAll(spec, p));
    }

    @PutMapping("/{id}/restore")
    public ApiResponse<?> restore(@PathVariable Integer id){
        Product db = repo.findById(id).orElseThrow(()->new IllegalArgumentException("记录不存在"));
        db.setIs_deleted(false); repo.save(db); return ApiResponse.ok(null);
    }

    @DeleteMapping("/{id}/purge")
    public ApiResponse<?> purge(@PathVariable Integer id){ repo.deleteById(id); return ApiResponse.ok(null); }

    @PutMapping("/batch/status")
    public ApiResponse<?> batchStatus(@RequestBody java.util.List<Integer> ids, @RequestParam("active") boolean active){
        java.util.List<Product> list = repo.findAllById(ids);
        for (Product p: list){ p.setIs_active(active); }
        repo.saveAll(list);
        return ApiResponse.ok(null);
    }

    @PutMapping("/batch/featured")
    public ApiResponse<?> batchFeatured(@RequestBody java.util.List<Integer> ids, @RequestParam("featured") boolean featured){
        java.util.List<Product> list = repo.findAllById(ids);
        for (Product p: list){ p.setIs_featured(featured); }
        repo.saveAll(list);
        return ApiResponse.ok(null);
    }
}
