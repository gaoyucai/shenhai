// modules/company/controller/PublicCompanyController.java
package com.example.admin.modules.company.controller;

import com.example.admin.common.api.ApiResponse;
import com.example.admin.modules.company.entity.CompanyInfo;
import com.example.admin.modules.company.repo.*;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.Comparator;
import java.util.Optional;

@RestController
@RequestMapping("/api")
public class PublicCompanyController {
    private final CompanyInfoRepository infoRepo;
    private final TeamMemberRepository teamRepo;
    private final ObjectMapper objectMapper;
    public PublicCompanyController(CompanyInfoRepository i, TeamMemberRepository t, ObjectMapper mapper){ this.infoRepo=i; this.teamRepo=t; this.objectMapper = mapper; }

    @GetMapping("/about")
    public ApiResponse<Map<String, Object>> about(@RequestParam(value = "lang", required = false) String lang){
        Map<String, Object> data = new LinkedHashMap<>();
        java.util.List<String> sections = java.util.Arrays.asList("company_name", "about", "history", "values", "seo_title", "seo_description");
        String resolvedLang = (lang == null || lang.trim().isEmpty()) ? "zh" : lang.trim();
        java.util.List<com.example.admin.modules.company.entity.CompanyInfo> list = infoRepo.findActiveBySectionsAndLangAndPlatform(sections, resolvedLang, "website");
        if ((list == null || list.isEmpty()) && !"zh".equalsIgnoreCase(resolvedLang)) {
            list = infoRepo.findActiveBySectionsAndLangAndPlatform(sections, "zh", "website");
        }
        String companyName = null;
        String description = null;
        String history = null;
        java.util.List<String> values = new java.util.ArrayList<>();
        String seoTitle = null;
        String seoDesc = null;

        for (com.example.admin.modules.company.entity.CompanyInfo ci : list) {
            String sec = ci.getSection();
            if ("company_name".equalsIgnoreCase(sec)) companyName = ci.getContent();
            if ("about".equalsIgnoreCase(sec)) description = ci.getContent();
            if ("history".equalsIgnoreCase(sec)) history = ci.getContent();
            if ("values".equalsIgnoreCase(sec)) {
                // 如果 additional_data 是 JSON 数组字符串，可按需解析；此处保持空或前端处理
            }
            if ("seo_title".equalsIgnoreCase(sec)) seoTitle = ci.getContent();
            if ("seo_description".equalsIgnoreCase(sec)) seoDesc = ci.getContent();
        }

        data.put("company_name", companyName);
        data.put("description", description);
        data.put("history", history);
        data.put("values", values);
        data.put("team", teamRepo.findActiveOrdered());
        data.put("certifications", java.util.Collections.emptyList());
        if (seoTitle != null || seoDesc != null) {
            java.util.Map<String, String> seo = new LinkedHashMap<>();
            seo.put("title", seoTitle);
            seo.put("description", seoDesc);
            data.put("seo", seo);
        } else {
            data.put("seo", null);
        }
        return ApiResponse.ok(data, "About page data retrieved successfully");
    }

    @GetMapping("/contact/info")
    public ApiResponse<Map<String,Object>> contactInfo(@RequestParam(value = "lang", required = false) String lang,
                                                       @RequestParam(value = "platform", required = false, defaultValue = "website") String platform){
        String resolvedLang = (lang == null || lang.trim().isEmpty()) ? "zh" : lang.trim();
        java.util.List<String> sections = java.util.Arrays.asList("contact_address", "contact_phone", "contact_email", "contact_hours", "contact_social_title", "contact_social_links");
        java.util.List<CompanyInfo> primary = infoRepo.findActiveBySectionsAndLangAndPlatform(sections, resolvedLang, platform);
        java.util.List<CompanyInfo> fallback = java.util.Collections.emptyList();
        if ((primary == null || primary.isEmpty()) && !"zh".equalsIgnoreCase(resolvedLang)) {
            fallback = infoRepo.findActiveBySectionsAndLangAndPlatform(sections, "zh", platform);
        }

        java.util.Map<String,Object> result = new LinkedHashMap<>();
        result.put("lang", resolvedLang);
        result.put("platform", platform);
        result.put("address", resolveContent(primary, fallback, "contact_address", resolvedLang, platform));
        result.put("phone", resolveContent(primary, fallback, "contact_phone", resolvedLang, platform));
        result.put("email", resolveContent(primary, fallback, "contact_email", resolvedLang, platform));
        result.put("hours", resolveContent(primary, fallback, "contact_hours", resolvedLang, platform));
        result.put("socialTitle", resolveContent(primary, fallback, "contact_social_title", resolvedLang, platform));
        result.put("socialLinks", resolveSocialLinks(primary, fallback, resolvedLang, platform));
        result.put("raw", primary);
        return ApiResponse.ok(result, "Contact info fetched successfully");
    }

    private String resolveContent(java.util.List<CompanyInfo> primary,
                                  java.util.List<CompanyInfo> fallback,
                                  String section,
                                  String lang,
                                  String platform) {
        Optional<CompanyInfo> value = selectEntry(primary, section, lang, platform);
        if (!value.isPresent() && fallback != null && !fallback.isEmpty()) {
            value = selectEntry(fallback, section, "zh", platform);
        }
        return value.map(CompanyInfo::getContent).filter(this::hasText).map(String::trim).orElse(null);
    }

    private java.util.List<Map<String,Object>> resolveSocialLinks(java.util.List<CompanyInfo> primary,
                                                                  java.util.List<CompanyInfo> fallback,
                                                                  String lang,
                                                                  String platform){
        Optional<CompanyInfo> value = selectEntry(primary, "contact_social_links", lang, platform);
        if (!value.isPresent() && fallback != null && !fallback.isEmpty()) {
            value = selectEntry(fallback, "contact_social_links", "zh", platform);
        }
        return value.map(this::parseSocialLinks).orElseGet(java.util.Collections::emptyList);
    }

    private Optional<CompanyInfo> selectEntry(java.util.List<CompanyInfo> list,
                                              String section,
                                              String lang,
                                              String platform){
        if (list == null || list.isEmpty()) {
            return Optional.empty();
        }
        return list.stream()
                .filter(ci -> section.equalsIgnoreCase(ci.getSection()))
                .sorted(Comparator
                        .<CompanyInfo>comparingInt(ci -> langPriority(ci.getLang(), lang))
                        .thenComparingInt(ci -> platformPriority(ci.getPlatform(), platform))
                        .thenComparing(CompanyInfo::getId, Comparator.nullsLast(Comparator.reverseOrder())))
                .findFirst();
    }

    private int langPriority(String actual, String expected){
        if (!hasText(expected)) {
            return actual == null ? 0 : 1;
        }
        if (actual == null) {
            return 1;
        }
        return actual.equalsIgnoreCase(expected) ? 0 : 2;
    }

    private int platformPriority(String actual, String expected){
        if (!hasText(expected)) {
            return actual == null ? 0 : 1;
        }
        if (actual == null) {
            return 1;
        }
        return actual.equalsIgnoreCase(expected) ? 0 : 2;
    }

    private boolean hasText(String value){
        return value != null && !value.trim().isEmpty();
    }

    private java.util.List<Map<String,Object>> parseSocialLinks(CompanyInfo ci){
        String payload = hasText(ci.getAdditional_data()) ? ci.getAdditional_data() : ci.getContent();
        if (!hasText(payload)) {
            return java.util.Collections.emptyList();
        }
        try {
            JsonNode node = objectMapper.readTree(payload);
            if (node.isArray()) {
                return objectMapper.convertValue(node, new TypeReference<java.util.List<Map<String,Object>>>(){});
            }
            if (node.isObject()) {
                Map<String,Object> single = objectMapper.convertValue(node, new TypeReference<Map<String,Object>>(){});
                return java.util.Collections.singletonList(single);
            }
        } catch (Exception ignored) {}

        java.util.List<Map<String,Object>> links = new java.util.ArrayList<>();
        for (String line : payload.split("\\r?\\n")) {
            if (!hasText(line)) continue;
            String[] parts = line.split("\\|", 3);
            Map<String,Object> map = new LinkedHashMap<>();
            if (parts.length == 1) {
                map.put("label", parts[0].trim());
                map.put("url", parts[0].trim());
            } else {
                map.put("label", parts[0].trim());
                map.put("url", parts[1].trim());
                if (parts.length == 3 && hasText(parts[2])) {
                    map.put("icon", parts[2].trim());
                }
            }
            links.add(map);
        }
        return links;
    }
}
