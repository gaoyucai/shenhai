// modules/form/controller/AdminContactController.java
package com.example.admin.modules.form.controller;

import com.example.admin.common.api.ApiResponse;
import com.example.admin.modules.form.entity.ContactSubmission;
import com.example.admin.modules.form.repo.ContactSubmissionRepository;
import org.springframework.data.domain.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;

@RestController
@RequestMapping("/api/admin/contacts")
@PreAuthorize("hasAnyAuthority('admin','super_admin')")
public class AdminContactController {
    private final ContactSubmissionRepository repo;
    public AdminContactController(ContactSubmissionRepository r){ this.repo=r; }

    @GetMapping
    public ApiResponse<Page<ContactSubmission>> page(@RequestParam(defaultValue="1") int page,
                                                     @RequestParam(defaultValue="20") int size,
                                                     @RequestParam(required=false) String status){
        Pageable p = PageRequest.of(Math.max(0,page-1), size, Sort.by("created_at").descending());
        Page<ContactSubmission> res = (status==null? repo.findAll(p) : repo.findAllByStatus(status, p));
        return ApiResponse.ok(res);
    }

    @PutMapping("/{id}/status")
    public ApiResponse<?> setStatus(@PathVariable Integer id, @RequestParam String status){
        ContactSubmission cs = repo.findById(id).orElseThrow(()->new IllegalArgumentException("记录不存在"));
        cs.setStatus(status); repo.save(cs); return ApiResponse.ok(null);
    }
}
