package com.example.admin.modules.product.controller;

import com.example.admin.common.api.ApiResponse;
import com.example.admin.modules.product.entity.Solution;
import com.example.admin.modules.product.entity.SolutionDocument;
import com.example.admin.modules.product.entity.SolutionI18n;
import com.example.admin.modules.product.repo.SolutionI18nRepository;
import com.example.admin.modules.product.repo.SolutionRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/admin/solutions")
@PreAuthorize("hasAnyAuthority('admin','super_admin')")
public class AdminSolutionI18nController {
    private final SolutionRepository solutionRepo;
    private final SolutionI18nRepository i18nRepo;

    public AdminSolutionI18nController(SolutionRepository solutionRepo, SolutionI18nRepository i18nRepo) {
        this.solutionRepo = solutionRepo;
        this.i18nRepo = i18nRepo;
    }

    @GetMapping("/{id}/i18n")
    public ApiResponse<SolutionI18n> getI18n(@PathVariable("id") Integer id,
                                             @RequestParam("lang") String lang) {
        Solution solution = solutionRepo.findById(id).orElseThrow(() -> new IllegalArgumentException("解决方案不存在"));
        SolutionI18n entity = i18nRepo.findBySolutionIdAndLang(solution.getId(), lang).orElse(null);
        if (entity != null && entity.getDocuments() == null) {
            entity.setDocuments(new ArrayList<>());
        }
        return ApiResponse.ok(entity);
    }

    @PutMapping("/{id}/i18n")
    public ApiResponse<SolutionI18n> upsertI18n(@PathVariable("id") Integer id,
                                                @RequestParam("lang") String lang,
                                                @Valid @RequestBody SolutionI18n body) {
        Solution solution = solutionRepo.findById(id).orElseThrow(() -> new IllegalArgumentException("解决方案不存在"));
        SolutionI18n entity = i18nRepo.findBySolutionIdAndLang(solution.getId(), lang).orElseGet(SolutionI18n::new);
        entity.setSolutionId(solution.getId());
        entity.setLang(lang);
        entity.setName(body.getName());
        entity.setTitle(body.getTitle());
        entity.setSubtitle(body.getSubtitle());
        entity.setDescription(body.getDescription());
        entity.setDetailed_content(body.getDetailed_content());
        entity.setSeo_title(body.getSeo_title());
        entity.setSeo_description(body.getSeo_description());
        List<SolutionDocument> docs = body.getDocuments() == null
                ? new ArrayList<>()
                : new ArrayList<>(body.getDocuments());
        entity.setDocuments(docs);
        Timestamp now = Timestamp.from(Instant.now());
        if (entity.getId() == null) {
            entity.setCreated_at(now);
        }
        entity.setUpdated_at(now);
        return ApiResponse.ok(i18nRepo.save(entity));
    }
}
