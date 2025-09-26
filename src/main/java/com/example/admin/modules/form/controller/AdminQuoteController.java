// modules/form/controller/AdminQuoteController.java
package com.example.admin.modules.form.controller;

import com.example.admin.common.api.ApiResponse;
import com.example.admin.modules.form.entity.QuoteRequest;
import com.example.admin.modules.form.repo.QuoteRequestRepository;
import org.springframework.data.domain.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@RequestMapping("/api/admin/quotes")
@PreAuthorize("hasAnyAuthority('admin','super_admin')")
public class AdminQuoteController {
    private final QuoteRequestRepository repo;
    public AdminQuoteController(QuoteRequestRepository r){ this.repo=r; }

    @GetMapping
    public ApiResponse<Page<QuoteRequest>> page(@RequestParam(defaultValue = "1") int page,
                                                @RequestParam(defaultValue = "20") int size,
                                                @RequestParam(required = false) String status){
        Pageable p = PageRequest.of(Math.max(0,page-1), size, Sort.by("created_at").descending());
        Page<QuoteRequest> res = repo.pageByStatus(status, p);
        return ApiResponse.ok(res);
    }

    @PutMapping("/{id}/status")
    public ApiResponse<?> setStatus(@PathVariable Integer id, @RequestParam String status){
        QuoteRequest q = repo.findById(id).orElseThrow(()->new IllegalArgumentException("记录不存在"));
        q.setStatus(status); repo.save(q); return ApiResponse.ok(null);
    }

    @PutMapping("/{id}")
    @Transactional
    public ApiResponse<QuoteRequest> update(@PathVariable Integer id, @Valid @RequestBody QuoteRequest upd){
        QuoteRequest db = repo.findById(id).orElseThrow(()->new IllegalArgumentException("记录不存在"));
        upd.setId(db.getId());
        return ApiResponse.ok(repo.save(upd));
    }
}

