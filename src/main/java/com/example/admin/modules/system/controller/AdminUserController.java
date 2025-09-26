// modules/system/controller/AdminUserController.java
package com.example.admin.modules.system.controller;

import com.example.admin.common.api.ApiResponse;
import com.example.admin.modules.system.entity.AdminUser;
import com.example.admin.modules.system.repo.AdminUserRepository;
import org.springframework.data.domain.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;
 

import javax.validation.Valid;
import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;

@RestController
@RequestMapping("/api/admin/users")
public class AdminUserController {
    private final AdminUserRepository repo;
    private final BCryptPasswordEncoder encoder;
    public AdminUserController(AdminUserRepository r, BCryptPasswordEncoder e){ this.repo=r; this.encoder=e; }

    @GetMapping
    @PreAuthorize("hasAnyAuthority('admin','super_admin')")
    public ApiResponse<Page<AdminUser>> page(@RequestParam(defaultValue="1") int page,
                                             @RequestParam(defaultValue="20") int size,
                                             @RequestParam(required=false) String q,
                                             @RequestParam(required=false) String role,
                                             @RequestParam(required=false, name="active") Boolean active){
        Pageable p = PageRequest.of(Math.max(0,page-1), size, Sort.by("id").descending());
        org.springframework.data.jpa.domain.Specification<AdminUser> spec = (root, cq, cb) -> {
            java.util.List<javax.persistence.criteria.Predicate> ps = new java.util.ArrayList<>();
            if (q!=null && !q.trim().isEmpty()){
                String like = "%"+q.trim()+"%";
                ps.add(cb.or(cb.like(root.get("username"), like), cb.like(root.get("email"), like), cb.like(root.get("full_name"), like)));
            }
            if (role!=null && !role.trim().isEmpty()) ps.add(cb.equal(root.get("role"), role));
            if (active!=null) ps.add(cb.equal(root.get("isActive"), active));
            return cb.and(ps.toArray(new javax.persistence.criteria.Predicate[0]));
        };
        return ApiResponse.ok(repo.findAll(spec, p));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('super_admin')")
    public ApiResponse<AdminUser> create(@Valid @RequestBody CreateReq req){
        AdminUser u = new AdminUser();
        u.setUsername(req.username);
        u.setEmail(req.email);
        u.setFull_name(req.full_name);
        u.setRole(req.role);
        u.setIsActive(true);
        u.setPassword_hash(encoder.encode(req.password));
        AdminUser saved = repo.save(u);
        return ApiResponse.ok(saved);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('super_admin')")
    public ApiResponse<AdminUser> update(@PathVariable Integer id, @Valid @RequestBody UpdateReq req){
        AdminUser u = repo.findById(id).orElseThrow(()->new IllegalArgumentException("用户不存在"));
        u.setEmail(req.email);
        u.setFull_name(req.full_name);
        u.setRole(req.role);
        u.setIsActive(req.is_active);
        AdminUser saved = repo.save(u);
        return ApiResponse.ok(saved);
    }

    @PutMapping("/{id}/password")
    @PreAuthorize("hasAuthority('super_admin')")
    public ApiResponse<?> resetPassword(@PathVariable Integer id, @RequestBody PasswordReq req){
        AdminUser u = repo.findById(id).orElseThrow(()->new IllegalArgumentException("用户不存在"));
        u.setPassword_hash(encoder.encode(req.newPassword));
        repo.save(u);
        return ApiResponse.ok(null);
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasAuthority('super_admin')")
    public ApiResponse<?> setStatus(@PathVariable Integer id, @RequestParam("active") boolean active){
        AdminUser u = repo.findById(id).orElseThrow(()->new IllegalArgumentException("用户不存在"));
        u.setIsActive(active);
        repo.save(u);
        return ApiResponse.ok(null);
    }

    

    public static class CreateReq{
        @NotBlank public String username;
        @Email @NotBlank public String email;
        public String full_name;
        @NotBlank public String role; // super_admin, admin, editor, viewer
        @NotBlank public String password;
    }
    public static class UpdateReq{
        @Email @NotBlank public String email;
        public String full_name;
        @NotBlank public String role;
        public Boolean is_active = true;
    }
    public static class PasswordReq{ @NotBlank public String newPassword; }
}
