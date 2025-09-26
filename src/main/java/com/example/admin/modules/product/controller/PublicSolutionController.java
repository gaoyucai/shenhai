// modules/product/controller/PublicSolutionController.java
package com.example.admin.modules.product.controller;

import com.example.admin.common.api.ApiResponse;
import com.example.admin.modules.product.entity.*;
import com.example.admin.modules.product.repo.*;
// no paging import needed after manual pagination
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api")
public class PublicSolutionController {
    private final SolutionRepository solutionRepo;
    private final SolutionProductRepository solPrdRepo;
    private final ProductRepository productRepo;
    private final ProductCategoryRepository categoryRepo;

    public PublicSolutionController(SolutionRepository s,
                                    SolutionProductRepository sp,
                                    ProductRepository pr,
                                    ProductCategoryRepository categoryRepo){
        this.solutionRepo=s; this.solPrdRepo=sp; this.productRepo=pr; this.categoryRepo = categoryRepo;
    }

    @GetMapping("/solutions")
    public ApiResponse<Map<String,Object>> list(
            @RequestParam(value = "featured_only", required = false) Boolean featuredOnly,
            @RequestParam(value = "category", required = false) String category,
            @RequestParam(value = "tag", required = false) String tag,
            @RequestParam(value = "search", required = false) String search,
            @RequestParam(value = "page", defaultValue = "1") int page,
            @RequestParam(value = "limit", defaultValue = "10") int limit,
            @RequestParam(value = "lang", required = false) String lang
    ){
        try {
            // 简化：使用已按 sort_order,id 排序的方法获取全部，再手动分页和过滤
            List<Solution> all = solutionRepo.findActiveOrdered();
            List<Solution> filtered = new ArrayList<>(all);
            if (featuredOnly != null && featuredOnly) {
                filtered.removeIf(s -> !Boolean.TRUE.equals(s.getIs_featured()));
            }
            if (search != null && !search.trim().isEmpty()){
                String q = search.trim().toLowerCase(Locale.ROOT);
                filtered.removeIf(s -> !containsAny(s, q));
            }
            if (tag != null && !tag.trim().isEmpty()){
                String t = tag.trim().toLowerCase(Locale.ROOT);
                filtered.removeIf(s -> !matchesTag(s, t));
            }
            if (category != null && !category.trim().isEmpty()){
                String cat = category.trim().toLowerCase(Locale.ROOT);
                Map<Integer, List<Integer>> productIdsCacheForFilter = new HashMap<>();
                Map<Integer, Product> productCacheForFilter = new HashMap<>();
                Map<Integer, ProductCategory> categoryCacheForFilter = new HashMap<>();
                filtered.removeIf(s -> {
                    List<String> cats = resolveCategorySlugs(s.getId(), productIdsCacheForFilter, productCacheForFilter, categoryCacheForFilter);
                    return cats.stream().noneMatch(slug -> slug.equalsIgnoreCase(cat));
                });
            }
            int p = Math.max(1, page);
            int l = Math.min(Math.max(1, limit), 100);
            int from = Math.min((p-1)*l, filtered.size());
            int to = Math.min(from + l, filtered.size());
            List<Solution> slice = filtered.subList(from, to);

            List<SolutionDto> items = new ArrayList<>();
            Map<Integer, List<Integer>> productIdsCache = new HashMap<>();
            Map<Integer, Product> productCache = new HashMap<>();
            Map<Integer, ProductCategory> categoryCache = new HashMap<>();
            for (Solution s : slice) items.add(toDto(s, false, productIdsCache, productCache, categoryCache));

            Map<String,Object> pagination = new LinkedHashMap<>();
            pagination.put("page", p);
            pagination.put("limit", l);
            pagination.put("total", filtered.size());
            pagination.put("total_pages", (int)Math.ceil(filtered.size()/(double)l));
            pagination.put("has_next", to < filtered.size());
            pagination.put("has_prev", from > 0);

            Map<String,Object> resp = new LinkedHashMap<>();
            resp.put("items", items);
            resp.put("pagination", pagination);
            return ApiResponse.ok(resp, "Solutions retrieved successfully");
        } catch (Exception ex) {
            java.util.Map<String,Object> details = new java.util.LinkedHashMap<>();
            details.put("exception", ex.getClass().getName());
            details.put("message", ex.getMessage());
            return ApiResponse.fail("INTERNAL_ERROR", "系统错误", details);
        }
    }

    private boolean containsAny(Solution s, String q){
        if (matchesText(s.getName(), q)) return true;
        if (matchesText(s.getSlug(), q)) return true;
        if (matchesText(s.getTitle(), q)) return true;
        if (matchesText(s.getSubtitle(), q)) return true;
        if (matchesText(s.getDescription(), q)) return true;
        if (matchesCollection(s.getFeatures(), q)) return true;
        if (matchesCollection(s.getApplications(), q)) return true;
        if (matchesCollection(s.getTarget_industries(), q)) return true;
        if (matchesCollection(s.getKey_benefits(), q)) return true;
        return false;
    }

    @GetMapping("/solutions/{slug}")
    public ApiResponse<SolutionDto> detail(@PathVariable String slug,
                                           @RequestParam(value = "lang", required = false) String lang){
        try{
            Solution s = solutionRepo.findBySlug(slug).orElseThrow(()->new IllegalArgumentException("解决方案不存在"));
            Map<Integer, List<Integer>> productIdsCache = new HashMap<>();
            Map<Integer, Product> productCache = new HashMap<>();
            Map<Integer, ProductCategory> categoryCache = new HashMap<>();
            SolutionDto dto = toDto(s, true, productIdsCache, productCache, categoryCache);
            return ApiResponse.ok(dto, "Solution retrieved successfully");
        } catch(Exception ex){
            java.util.Map<String,Object> details = new java.util.LinkedHashMap<>();
            details.put("exception", ex.getClass().getName());
            details.put("message", ex.getMessage());
            return ApiResponse.fail("INTERNAL_ERROR", "系统错误", details);
        }
    }

    private SolutionDto toDto(Solution s,
                              boolean includeRelated,
                              Map<Integer, List<Integer>> productIdsCache,
                              Map<Integer, Product> productCache,
                              Map<Integer, ProductCategory> categoryCache){
        SolutionDto dto = new SolutionDto();
        dto.id = s.getSlug();
        dto.title = s.getTitle() != null ? s.getTitle() : s.getName();
        dto.subtitle = s.getSubtitle();
        dto.description = s.getDescription();
        dto.image = s.getImage_url();
        dto.features = s.getFeatures() == null ? new ArrayList<>() : new ArrayList<>(s.getFeatures());
        dto.applications = s.getApplications() == null ? new ArrayList<>() : new ArrayList<>(s.getApplications());
        dto.benefits = s.getKey_benefits() == null ? new ArrayList<>() : new ArrayList<>(s.getKey_benefits());
        dto.gallery = s.getGallery() == null ? new ArrayList<>() : new ArrayList<>(s.getGallery());
        dto.documents = s.getDocuments() == null ? new ArrayList<>() : new ArrayList<>(s.getDocuments());
        dto.related_products = new ArrayList<>();
        dto.tags = s.getTarget_industries() == null ? Collections.emptyList() : new ArrayList<>(s.getTarget_industries());
        dto.is_featured = Boolean.TRUE.equals(s.getIs_featured());
        List<String> categorySlugs = resolveCategorySlugs(s.getId(), productIdsCache, productCache, categoryCache);
        dto.category = categorySlugs.isEmpty() ? null : categorySlugs.get(0);
        if (includeRelated){
            List<Integer> ids = productIdsCache.computeIfAbsent(s.getId(), solPrdRepo::findProductIdsBySolutionId);
            if (!ids.isEmpty()){
                for (Integer pid : ids) {
                    Product product = productCache.computeIfAbsent(pid, id -> productRepo.findById(id).orElse(null));
                    if (product != null && product.getSlug()!=null) {
                        dto.related_products.add(product.getSlug());
                    }
                }
            }
        }
        dto.published_at = null;
        return dto;
    }

    private boolean matchesTag(Solution solution, String tag){
        if (matchesCollection(solution.getTarget_industries(), tag)) return true;
        if (matchesCollection(solution.getApplications(), tag)) return true;
        if (matchesCollection(solution.getFeatures(), tag)) return true;
        if (matchesCollection(solution.getKey_benefits(), tag)) return true;
        return false;
    }

    private boolean matchesCollection(Collection<String> values, String q){
        if (values == null) return false;
        for (String v : values){
            if (matchesText(v, q)) return true;
        }
        return false;
    }

    private boolean matchesText(String value, String q){
        return value != null && value.toLowerCase(Locale.ROOT).contains(q);
    }

    private List<String> resolveCategorySlugs(int solutionId,
                                              Map<Integer, List<Integer>> productIdsCache,
                                              Map<Integer, Product> productCache,
                                              Map<Integer, ProductCategory> categoryCache){
        List<Integer> productIds = productIdsCache.computeIfAbsent(solutionId, solPrdRepo::findProductIdsBySolutionId);
        if (productIds.isEmpty()) return Collections.emptyList();
        Set<String> slugs = new LinkedHashSet<>();
        for (Integer pid : productIds){
            Product product = productCache.computeIfAbsent(pid, id -> productRepo.findById(id).orElse(null));
            if (product == null || product.getCategory_id() == null) continue;
            Integer cid = product.getCategory_id();
            ProductCategory category = categoryCache.computeIfAbsent(cid, id -> categoryRepo.findById(id).orElse(null));
            if (category != null && category.getSlug()!=null) {
                slugs.add(category.getSlug());
            }
        }
        return new ArrayList<>(slugs);
    }

    // DTO aligned with OpenAPI Solution
    public static class SolutionDto {
        public String id;
        public String title;
        public String subtitle;
        public String description;
        public String image;
        public List<String> features;
        public List<String> applications;
        public List<String> benefits;
        public List<String> gallery;
        public List<SolutionDocument> documents;
        public List<String> related_products;
        public List<String> tags;
        public String category;
        public Boolean is_featured;
        public String published_at;
    }
}
