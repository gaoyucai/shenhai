// modules/company/controller/AdminCompanyController.java
package com.example.admin.modules.company.controller;

import com.example.admin.common.api.ApiResponse;
import com.example.admin.modules.company.entity.CompanyInfo;
import com.example.admin.modules.company.entity.TeamMember;
import com.example.admin.modules.company.repo.CompanyInfoRepository;
import com.example.admin.modules.company.repo.TeamMemberRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.data.domain.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@RequestMapping("/api/admin/company")
@PreAuthorize("hasAnyAuthority('admin','super_admin')")
public class AdminCompanyController {
    private final CompanyInfoRepository infoRepo;
    private final TeamMemberRepository teamRepo;
    private final ObjectMapper objectMapper;
    public AdminCompanyController(CompanyInfoRepository i, TeamMemberRepository t, ObjectMapper mapper){ this.infoRepo=i; this.teamRepo=t; this.objectMapper = mapper; }

    // CompanyInfo CRUD
    @GetMapping("/info")
    public ApiResponse<Page<CompanyInfo>> infoPage(@RequestParam(defaultValue="1") int page,
                                                   @RequestParam(defaultValue="20") int size){
        Pageable p = PageRequest.of(Math.max(0,page-1), size, Sort.by("id").descending());
        return ApiResponse.ok(infoRepo.findAll(p));
    }
    @PostMapping("/info")
    public ApiResponse<CompanyInfo> createInfo(@Valid @RequestBody CompanyInfo ci){
        CompanyInfo normalized = normalizeForSave(ci, null);
        infoRepo.findBySectionAndLangAndPlatform(normalized.getSection(), normalized.getLang(), normalized.getPlatform())
                .ifPresent(existing -> { throw new IllegalArgumentException("已存在相同 section/语言/平台 的公司信息"); });
        normalized.setId(null);
        return ApiResponse.ok(infoRepo.save(normalized));
    }
    @PutMapping("/info/{id}")
    public ApiResponse<CompanyInfo> updateInfo(@PathVariable Integer id, @Valid @RequestBody CompanyInfo upd){
        CompanyInfo db = infoRepo.findById(id).orElseThrow(()->new IllegalArgumentException("记录不存在"));
        CompanyInfo normalized = normalizeForSave(upd, db);
        infoRepo.findBySectionAndLangAndPlatform(normalized.getSection(), normalized.getLang(), normalized.getPlatform())
                .ifPresent(existing -> {
                    if (!existing.getId().equals(db.getId())) {
                        throw new IllegalArgumentException("已存在相同 section/语言/平台 的公司信息");
                    }
                });
        copyMutableFields(db, normalized);
        return ApiResponse.ok(infoRepo.save(db));
    }
    @DeleteMapping("/info/{id}")
    public ApiResponse<?> deleteInfo(@PathVariable Integer id){ infoRepo.deleteById(id); return ApiResponse.ok(null); }

    private CompanyInfo normalizeForSave(CompanyInfo source, CompanyInfo fallback){
        CompanyInfo normalized = new CompanyInfo();
        String section = StringUtils.hasText(source.getSection()) ? source.getSection().trim() : (fallback != null ? fallback.getSection() : null);
        if (!StringUtils.hasText(section)) {
            throw new IllegalArgumentException("section 不能为空");
        }
        normalized.setSection(section);

        String displayName = source.getDisplayName() != null ? source.getDisplayName().trim() : (fallback != null ? fallback.getDisplayName() : section);
        if (!StringUtils.hasText(displayName)) {
            displayName = section;
        }
        normalized.setDisplayName(displayName);

        String lang = StringUtils.hasText(source.getLang()) ? source.getLang().trim() : (fallback != null && StringUtils.hasText(fallback.getLang()) ? fallback.getLang() : "zh");
        normalized.setLang(lang);

        String platform = StringUtils.hasText(source.getPlatform()) ? source.getPlatform().trim() : (fallback != null && StringUtils.hasText(fallback.getPlatform()) ? fallback.getPlatform() : "website");
        normalized.setPlatform(platform);

        normalized.setTitle(source.getTitle() != null ? source.getTitle() : (fallback != null ? fallback.getTitle() : null));
        normalized.setContent(source.getContent() != null ? source.getContent() : (fallback != null ? fallback.getContent() : null));

        String additional = source.getAdditional_data() != null ? source.getAdditional_data().trim() : (fallback != null ? fallback.getAdditional_data() : null);
        if (!StringUtils.hasText(additional)) {
            additional = null;
        } else {
            try {
                objectMapper.readTree(additional);
            } catch (Exception e) {
                throw new IllegalArgumentException("附加JSON格式不正确", e);
            }
        }
        normalized.setAdditional_data(additional);

        normalized.setSort_order(source.getSort_order() != null ? source.getSort_order() : (fallback != null ? fallback.getSort_order() : 0));
        normalized.setIs_active(source.getIs_active() != null ? source.getIs_active() : (fallback != null ? fallback.getIs_active() : Boolean.TRUE));
        normalized.setIs_deleted(source.getIs_deleted() != null ? source.getIs_deleted() : (fallback != null ? fallback.getIs_deleted() : Boolean.FALSE));
        return normalized;
    }

    private void copyMutableFields(CompanyInfo target, CompanyInfo normalized){
        target.setSection(normalized.getSection());
        target.setDisplayName(normalized.getDisplayName());
        target.setLang(normalized.getLang());
        target.setPlatform(normalized.getPlatform());
        target.setTitle(normalized.getTitle());
        target.setContent(normalized.getContent());
        target.setAdditional_data(normalized.getAdditional_data());
        target.setSort_order(normalized.getSort_order());
        target.setIs_active(normalized.getIs_active());
        target.setIs_deleted(normalized.getIs_deleted());
    }

    // TeamMember CRUD
    @GetMapping("/team")
    public ApiResponse<Page<TeamMember>> teamPage(@RequestParam(defaultValue="1") int page,
                                                  @RequestParam(defaultValue="20") int size){
        Pageable p = PageRequest.of(Math.max(0,page-1), size, Sort.by("id").descending());
        return ApiResponse.ok(teamRepo.findAll(p));
    }
    @PostMapping("/team")
    public ApiResponse<TeamMember> createTeam(@Valid @RequestBody TeamMember t){ return ApiResponse.ok(teamRepo.save(t)); }
    @PutMapping("/team/{id}")
    public ApiResponse<TeamMember> updateTeam(@PathVariable Integer id, @Valid @RequestBody TeamMember upd){
        TeamMember db = teamRepo.findById(id).orElseThrow(()->new IllegalArgumentException("成员不存在"));
        upd.setId(db.getId()); return ApiResponse.ok(teamRepo.save(upd));
    }
    @DeleteMapping("/team/{id}")
    public ApiResponse<?> deleteTeam(@PathVariable Integer id){ teamRepo.deleteById(id); return ApiResponse.ok(null); }
}
