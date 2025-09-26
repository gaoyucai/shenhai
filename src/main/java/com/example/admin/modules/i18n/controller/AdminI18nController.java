// modules/i18n/controller/AdminI18nController.java
package com.example.admin.modules.i18n.controller;

import com.example.admin.common.api.ApiResponse;
import com.example.admin.modules.i18n.entity.StaticTranslation;
import com.example.admin.modules.i18n.repo.StaticTranslationRepository;
import org.springframework.data.domain.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.persistence.criteria.Predicate;
import javax.validation.Valid;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/admin/i18n")
@PreAuthorize("hasAnyAuthority('admin','super_admin')")
public class AdminI18nController {
    private final StaticTranslationRepository staticRepo;
    public AdminI18nController(StaticTranslationRepository s){ this.staticRepo=s; }

    // Static translations
    @GetMapping("/statics")
    public ApiResponse<Page<StaticTranslation>> statics(@RequestParam(defaultValue="1") int page,
                                                        @RequestParam(defaultValue="20") int size,
                                                        @RequestParam(required=false) String lang,
                                                        @RequestParam(required=false) String context,
                                                        @RequestParam(required=false) String platform,
                                                        @RequestParam(required=false, defaultValue = "false") boolean includeDeleted){
        Pageable p = PageRequest.of(Math.max(0,page-1), size, Sort.by("id").descending());
        Page<StaticTranslation> res = staticRepo.findAll((root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (!includeDeleted) {
                predicates.add(cb.isFalse(root.get("is_deleted")));
            }
            if (lang!=null && !lang.trim().isEmpty()) {
                predicates.add(cb.equal(root.get("languageCode"), lang.trim()));
            }
            if (context!=null && !context.trim().isEmpty()) {
                predicates.add(cb.equal(root.get("context"), context.trim()));
            }
            if (platform!=null && !platform.trim().isEmpty()) {
                predicates.add(cb.equal(root.get("platform"), platform.trim()));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        }, p);
        return ApiResponse.ok(res);
    }
    @PostMapping("/statics")
    public ApiResponse<StaticTranslation> createStatic(@Valid @RequestBody StaticTranslation st){
        st.setId(null);
        return ApiResponse.ok(staticRepo.save(st));
    }
    @PutMapping("/statics/{id}")
    public ApiResponse<StaticTranslation> updateStatic(@PathVariable Integer id, @Valid @RequestBody StaticTranslation upd){
        StaticTranslation db = staticRepo.findById(id).orElseThrow(()->new IllegalArgumentException("记录不存在"));
        upd.setId(db.getId());
        if (upd.getDisplayName()==null || upd.getDisplayName().trim().isEmpty()) {
            upd.setDisplayName(db.getDisplayName());
        }
        if (upd.getLanguageCode()==null || upd.getLanguageCode().trim().isEmpty()) {
            upd.setLanguageCode(db.getLanguageCode());
        }
        if (upd.getPlatform()==null || upd.getPlatform().trim().isEmpty()) {
            upd.setPlatform(db.getPlatform());
        }
        return ApiResponse.ok(staticRepo.save(upd));
    }
    @DeleteMapping("/statics/{id}")
    public ApiResponse<?> deleteStatic(@PathVariable Integer id){ staticRepo.deleteById(id); return ApiResponse.ok(null); }

    
}
