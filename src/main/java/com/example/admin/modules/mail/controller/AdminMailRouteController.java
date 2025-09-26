package com.example.admin.modules.mail.controller;

import com.example.admin.common.api.ApiResponse;
import com.example.admin.modules.mail.entity.MailRoute;
import com.example.admin.modules.mail.repo.MailRouteRepository;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import javax.persistence.criteria.Predicate;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import java.sql.Timestamp;

@RestController
@RequestMapping("/api/admin/mail/routes")
@PreAuthorize("hasAnyAuthority('admin','super_admin')")
public class AdminMailRouteController {
    private final MailRouteRepository repo;
    public AdminMailRouteController(MailRouteRepository r){ this.repo=r; }

    @GetMapping
    public ApiResponse<Page<MailRoute>> page(@RequestParam(defaultValue = "1") int page,
                                             @RequestParam(defaultValue = "20") int size,
                                             @RequestParam(required = false) Boolean active,
                                             @RequestParam(required = false) String region,
                                             @RequestParam(required = false) String position,
                                             @RequestParam(defaultValue = "updatedAt") String sortBy,
                                             @RequestParam(defaultValue = "desc") String order){
        Sort sort = Sort.by(sortBy);
        sort = "asc".equalsIgnoreCase(order) ? sort.ascending() : sort.descending();
        Pageable p = PageRequest.of(Math.max(0, page-1), size, sort.and(Sort.by("id").descending()));

        Specification<MailRoute> spec = (root, q, cb) -> {
            Predicate predicate = cb.conjunction();
            if (active != null) predicate = cb.and(predicate, cb.equal(root.get("isActive"), active));
            if (region != null && !region.trim().isEmpty()) predicate = cb.and(predicate, cb.equal(cb.lower(root.get("region")), region.trim().toLowerCase()));
            if (position != null && !position.trim().isEmpty()) predicate = cb.and(predicate, cb.like(root.get("position"), "%" + position.trim() + "%"));
            return predicate;
        };
        Page<MailRoute> res = repo.findAll(spec, p);
        return ApiResponse.ok(res);
    }

    public static class UpsertDTO {
        @NotBlank public String region;
        public String owner; public String position; public String to_emails; public String cc_emails; public String bcc_emails; public Boolean is_active; public String description;
    }

    @PostMapping
    public ApiResponse<MailRoute> create(@Valid @RequestBody UpsertDTO dto){
        MailRoute mr = new MailRoute();
        mr.setRegion(dto.region.trim());
        mr.setOwner(dto.owner);
        mr.setPosition(dto.position);
        mr.setToEmails(dto.to_emails);
        mr.setCcEmails(dto.cc_emails);
        mr.setBccEmails(dto.bcc_emails);
        mr.setIsActive(dto.is_active==null? true : dto.is_active);
        mr.setDescription(dto.description);
        mr.setUpdatedAt(new Timestamp(System.currentTimeMillis()));
        return ApiResponse.ok(repo.save(mr));
    }

    @PutMapping("/{id}")
    public ApiResponse<MailRoute> update(@PathVariable Integer id, @Valid @RequestBody UpsertDTO dto){
        MailRoute db = repo.findById(id).orElseThrow(() -> new IllegalArgumentException("记录不存在"));
        db.setRegion(dto.region.trim());
        db.setOwner(dto.owner);
        db.setPosition(dto.position);
        db.setToEmails(dto.to_emails);
        db.setCcEmails(dto.cc_emails);
        db.setBccEmails(dto.bcc_emails);
        if (dto.is_active!=null) db.setIsActive(dto.is_active);
        db.setDescription(dto.description);
        db.setUpdatedAt(new Timestamp(System.currentTimeMillis()));
        return ApiResponse.ok(repo.save(db));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<?> delete(@PathVariable Integer id){
        MailRoute db = repo.findById(id).orElseThrow(() -> new IllegalArgumentException("记录不存在"));
        repo.deleteById(id); return ApiResponse.ok(null);
    }
}


