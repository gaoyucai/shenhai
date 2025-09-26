// modules/product/controller/AdminSolutionController.java
package com.example.admin.modules.product.controller;

import com.example.admin.common.api.ApiResponse;
import com.example.admin.modules.product.entity.Solution;
import com.example.admin.modules.product.entity.SolutionProduct;
import com.example.admin.modules.product.repo.SolutionProductRepository;
import com.example.admin.modules.product.repo.SolutionRepository;
import org.springframework.data.domain.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/admin/solutions")
@PreAuthorize("hasAnyAuthority('admin','super_admin')")
public class AdminSolutionController {
    private final SolutionRepository repo;
    private final SolutionProductRepository solPrdRepo;
    public AdminSolutionController(SolutionRepository r, SolutionProductRepository spr){ this.repo=r; this.solPrdRepo=spr; }

    @GetMapping
    public ApiResponse<Page<Solution>> page(@RequestParam(defaultValue = "1") int page,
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
        org.springframework.data.jpa.domain.Specification<Solution> spec = (root, cq, cb) -> {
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
    public ApiResponse<Solution> create(@Valid @RequestBody Solution s){
        return ApiResponse.ok(repo.save(s));
    }

    @PutMapping("/{id}")
    public ApiResponse<Solution> update(@PathVariable Integer id, @Valid @RequestBody Solution upd){
        Solution db = repo.findById(id).orElseThrow(()->new IllegalArgumentException("解决方案不存在"));
        upd.setId(db.getId());
        return ApiResponse.ok(repo.save(upd));
    }

    @GetMapping("/{id}/products")
    public ApiResponse<List<Integer>> linkedProducts(@PathVariable Integer id){
        repo.findById(id).orElseThrow(() -> new IllegalArgumentException("解决方案不存在"));
        return ApiResponse.ok(solPrdRepo.findProductIdsBySolutionId(id));
    }

    @DeleteMapping("/{id}")
    @Transactional
    public ApiResponse<?> delete(@PathVariable Integer id){
        Solution s = repo.findById(id).orElse(null);
        if (s!=null){ s.setIs_deleted(true); repo.save(s); }
        return ApiResponse.ok(null);
    }

    @GetMapping("/trash")
    public ApiResponse<Page<Solution>> trash(@RequestParam(defaultValue = "1") int page,
                                             @RequestParam(defaultValue = "20") int size){
        Pageable p = PageRequest.of(Math.max(0,page-1), size, Sort.by("id").descending());
        org.springframework.data.jpa.domain.Specification<Solution> spec = (root, cq, cb) -> cb.equal(root.get("is_deleted"), true);
        return ApiResponse.ok(repo.findAll(spec, p));
    }

    @PutMapping("/{id}/restore")
    public ApiResponse<?> restore(@PathVariable Integer id){
        Solution s = repo.findById(id).orElseThrow(()->new IllegalArgumentException("记录不存在"));
        s.setIs_deleted(false); repo.save(s); return ApiResponse.ok(null);
    }

    @DeleteMapping("/{id}/purge")
    public ApiResponse<?> purge(@PathVariable Integer id){ repo.deleteById(id); return ApiResponse.ok(null); }

    @PutMapping("/batch/status")
    public ApiResponse<?> batchStatus(@RequestBody java.util.List<Integer> ids, @RequestParam("active") boolean active){
        java.util.List<Solution> list = repo.findAllById(ids);
        for (Solution s: list){ s.setIs_active(active); }
        repo.saveAll(list);
        return ApiResponse.ok(null);
    }

    @PutMapping("/{id}/products")
    @Transactional
    public ApiResponse<?> setProducts(@PathVariable Integer id, @RequestBody List<Integer> productIds){
        repo.findById(id).orElseThrow(()->new IllegalArgumentException("解决方案不存在"));
        solPrdRepo.deleteBySolutionId(id);
        int order = 0;
        for (Integer pid: productIds){
            SolutionProduct sp = new SolutionProduct();
            sp.setSolution_id(id);
            sp.setProduct_id(pid);
            sp.setSort_order(order++);
            solPrdRepo.save(sp);
        }
        return ApiResponse.ok(null);
    }
}
