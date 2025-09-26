// modules/product/controller/PublicProductController.java
package com.example.admin.modules.product.controller;

import com.example.admin.common.api.ApiResponse;
import com.example.admin.modules.product.entity.*;
import com.example.admin.modules.product.repo.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Stream;

@RestController
@RequestMapping("/api")
public class PublicProductController {
    private final ProductCategoryRepository categoryRepo;
    private final ProductRepository productRepo;
    private final com.example.admin.modules.product.repo.ProductI18nRepository i18nRepo;
    private final String downloadsBaseDir;
    private final AtomicReference<Path> cachedDownloadsRoot = new AtomicReference<>();

    public PublicProductController(ProductCategoryRepository c,
                                   ProductRepository p,
                                   com.example.admin.modules.product.repo.ProductI18nRepository i18nRepo,
                                   @Value("${app.downloads.base-dir:downloads}") String downloadsBaseDir){
        this.categoryRepo=c; this.productRepo=p; this.i18nRepo = i18nRepo; this.downloadsBaseDir = downloadsBaseDir;
    }

    @GetMapping("/products/categories")
    public ApiResponse<List<ProductCategoryDto>> categories(@RequestParam(value = "featured", required = false) Boolean featured){
        List<ProductCategory> list = categoryRepo.findActiveOrdered();
        List<ProductCategoryDto> data = new ArrayList<>();
        for (ProductCategory c : list) {
            ProductCategoryDto dto = new ProductCategoryDto();
            dto.id = c.getSlug();
            dto.name = c.getName();
            dto.description = c.getDescription();
            dto.image = c.getImage_url();
            dto.icon = null;
            dto.product_count = null;
            dto.is_featured = false;
            dto.homepage_order = c.getSort_order();
            dto.seo_title = null;
            dto.seo_description = null;
            dto.featured_products = Collections.emptyList();
            data.add(dto);
        }
        return ApiResponse.ok(data, "Product categories retrieved successfully");
    }

    // GET /api/products?page=&limit=&category=&featured=&search=&lang=
    @GetMapping("/products")
    public ApiResponse<Map<String,Object>> products(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int limit,
            @RequestParam(required = false, name = "category") String categorySlug,
            @RequestParam(required = false) Boolean featured,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String lang
    ){
        try {
            Integer resolvedCategoryId = null;
            if (categorySlug != null && !categorySlug.isEmpty()) {
                resolvedCategoryId = categoryRepo.findBySlug(categorySlug).map(ProductCategory::getId).orElse(null);
            }

            Pageable pageable = PageRequest.of(Math.max(0, page - 1), limit, Sort.by("sort_order").ascending().and(Sort.by("id").ascending()));

            final Integer categoryId = resolvedCategoryId;
            Page<Product> p;
            if (search==null || search.trim().isEmpty()){
                p = productRepo.pageActive(categoryId, featured, pageable);
            } else {
                Specification<Product> spec = (root, cq, cb) -> {
                    List<javax.persistence.criteria.Predicate> predicates = new ArrayList<>();
                    predicates.add(cb.equal(root.get("is_active"), true));
                    predicates.add(cb.equal(root.get("is_deleted"), false));
                    if (categoryId != null) predicates.add(cb.equal(root.get("category_id"), categoryId));
                    if (featured != null) predicates.add(cb.equal(root.get("is_featured"), featured));
                    String like = "%" + search.trim() + "%";
                    predicates.add(cb.or(
                            cb.like(root.get("name"), like),
                            cb.like(root.get("description"), like)
                    ));
                    return cb.and(predicates.toArray(new javax.persistence.criteria.Predicate[0]));
                };
                p = productRepo.findAll(spec, pageable);
            }

            List<ProductDto> items = new ArrayList<>();
            for (Product pr : p.getContent()) {
                ProductDto dto = toProductDto(pr);
                if (lang != null && !lang.trim().isEmpty()) {
                    i18nRepo.findByProductIdAndLang(pr.getId(), lang).ifPresent(tr -> {
                        if (tr.getName()!=null) dto.name = tr.getName();
                        if (tr.getShort_description()!=null) dto.short_description = tr.getShort_description();
                        if (tr.getDescription()!=null) dto.description = tr.getDescription();
                        if (tr.getDetailed_description()!=null) dto.detailed_description = tr.getDetailed_description();
                        if (tr.getSeo_title()!=null) dto.seo_title = tr.getSeo_title();
                        if (tr.getSeo_description()!=null) dto.seo_description = tr.getSeo_description();
                        if (tr.getDocuments()!=null) dto.documents = new ArrayList<>(tr.getDocuments());
                    });
                }
                dto.downloads = buildDownloadsFor(dto.id);
                items.add(dto);
            }

            Map<String,Object> pagination = new LinkedHashMap<>();
            pagination.put("page", page);
            pagination.put("limit", limit);
            pagination.put("total", p.getTotalElements());
            pagination.put("total_pages", p.getTotalPages());
            pagination.put("has_next", p.hasNext());
            pagination.put("has_prev", p.hasPrevious());

            Map<String,Object> resp = new LinkedHashMap<>();
            resp.put("items", items);
            resp.put("pagination", pagination);
            return ApiResponse.ok(resp, "Products retrieved successfully");
        } catch (Exception ex) {
            java.util.Map<String,Object> details = new java.util.LinkedHashMap<>();
            details.put("exception", ex.getClass().getName());
            details.put("message", ex.getMessage());
            return ApiResponse.fail("INTERNAL_ERROR", "系统错误", details);
        }
    }

    // New detail path per spec: /api/products/detail/{id}
    @GetMapping("/products/detail/{id}")
    public ApiResponse<ProductDto> productDetail(@PathVariable("id") String slug,
                                                 @RequestParam(required = false) String lang){
        Product prd = productRepo.findBySlug(slug).orElseThrow(() -> new IllegalArgumentException("产品不存在"));
        ProductDto dto = toProductDto(prd);
        if (lang != null && !lang.trim().isEmpty()) {
            i18nRepo.findByProductIdAndLang(prd.getId(), lang).ifPresent(tr -> {
                if (tr.getName()!=null) dto.name = tr.getName();
                if (tr.getShort_description()!=null) dto.short_description = tr.getShort_description();
                if (tr.getDescription()!=null) dto.description = tr.getDescription();
                if (tr.getDetailed_description()!=null) dto.detailed_description = tr.getDetailed_description();
                if (tr.getSeo_title()!=null) dto.seo_title = tr.getSeo_title();
                if (tr.getSeo_description()!=null) dto.seo_description = tr.getSeo_description();
                if (tr.getDocuments()!=null) dto.documents = new ArrayList<>(tr.getDocuments());
            });
        }
        dto.downloads = buildDownloadsFor(dto.id);
        return ApiResponse.ok(dto, "Product retrieved successfully");
    }

    private ProductDto toProductDto(Product prd){
        ProductDto dto = new ProductDto();
        dto.id = prd.getSlug();
        dto.slug = prd.getSlug();
        dto.name = prd.getName();
        dto.model = null;
        dto.category_id = Optional.ofNullable(prd.getCategory_id())
                .flatMap(id -> categoryRepo.findById(id).map(ProductCategory::getSlug)).orElse(null);
        dto.description = prd.getDescription();
        dto.detailed_description = prd.getDetailed_description();
        dto.short_description = null;
        dto.specifications = prd.getSpecifications() == null ? new LinkedHashMap<>() : prd.getSpecifications();
        dto.features = prd.getFeatures() == null ? new ArrayList<>() : prd.getFeatures();
        dto.applications = prd.getApplications() == null ? new ArrayList<>() : prd.getApplications();
        List<String> images = new ArrayList<>();
        if (prd.getImage_url() != null && !prd.getImage_url().isEmpty()) images.add(prd.getImage_url());
        if (prd.getGallery() != null) images.addAll(prd.getGallery());
        dto.images = images;
        dto.price = prd.getPrice();
        dto.currency = prd.getCurrency();
        dto.is_featured = Boolean.TRUE.equals(prd.getIs_featured());
        dto.is_active = prd.getIs_active();
        dto.created_at = prd.getCreated_at() == null ? null : prd.getCreated_at().toInstant().toString();
        dto.updated_at = prd.getUpdated_at() == null ? null : prd.getUpdated_at().toInstant().toString();
        dto.downloads = Collections.emptyList();
        dto.documents = new ArrayList<>();
        dto.seo_title = null;
        dto.seo_description = null;
        return dto;
    }

    private List<DownloadItem> buildDownloadsFor(String productSlug){
        List<DownloadItem> list = new ArrayList<>();
        Path root = downloadsRoot();
        if (root == null || !Files.isDirectory(root)) {
            return list;
        }
        try (Stream<Path> stream = Files.list(root)) {
            stream.filter(Files::isRegularFile).forEach(path -> {
                Path normalized;
                try {
                    normalized = path.toRealPath(LinkOption.NOFOLLOW_LINKS);
                } catch (IOException ex) {
                    return;
                }
                if (!normalized.startsWith(root) || Files.isSymbolicLink(normalized)) {
                    return;
                }
                String filename = normalized.getFileName().toString();
                String base = filename.contains(".") ? filename.substring(0, filename.lastIndexOf('.')) : filename;
                if (!base.startsWith(productSlug + "-")) return;
                DownloadItem di = new DownloadItem();
                di.type = detectDownloadType(base);
                di.name = base;
                di.url = "/api/downloads/" + encodeFilename(filename);
                try {
                    di.file_size = String.valueOf(Files.size(normalized));
                } catch (IOException ignored) {
                    di.file_size = null;
                }
                list.add(di);
            });
        } catch (IOException ignored) {
        }
        return list;
    }

    private String encodeFilename(String filename) {
        try {
            return URLEncoder.encode(filename, StandardCharsets.UTF_8.name()).replace("+", "%20");
        } catch (Exception e) {
            return filename;
        }
    }

    private String detectDownloadType(String basename) {
        String lower = basename.toLowerCase(Locale.ROOT);
        if (lower.contains("datasheet")) return "datasheet";
        if (lower.contains("manual")) return "manual";
        if (lower.contains("brochure")) return "brochure";
        if (lower.contains("certificate")) return "certificate";
        return null;
    }

    private Path downloadsRoot() {
        Path cached = cachedDownloadsRoot.get();
        if (cached != null) {
            return cached;
        }
        Path resolved = Paths.get(downloadsBaseDir);
        if (!resolved.isAbsolute()) {
            resolved = Paths.get(System.getProperty("user.dir", "."), downloadsBaseDir);
        }
        resolved = resolved.toAbsolutePath().normalize();
        cachedDownloadsRoot.compareAndSet(null, resolved);
        return resolved;
    }

    // ===== DTOs aligned with OpenAPI =====
    public static class ProductCategoryDto {
        public String id;
        public String name;
        public String description;
        public String image;
        public String icon;
        public Integer product_count;
        public Boolean is_featured;
        public Integer homepage_order;
        public String seo_title;
        public String seo_description;
        public List<ProductDto> featured_products;
    }

    public static class ProductDto {
        public String id;
        public String name;
        public String model;
        public String category_id;
        public String description;
        public String short_description;
        public Map<String,String> specifications;
        public List<String> features;
        public List<String> applications;
        public List<String> images;
        public Double price;
        public String currency;
        public Boolean is_featured;
        public Boolean is_active;
        public String created_at;
        public String updated_at;
        public List<DownloadItem> downloads;
        public String detailed_description;
        public List<ProductI18nDocument> documents;
        public String seo_title;
        public String seo_description;
        public String slug;
    }

    public static class DownloadItem {
        public String type;
        public String name;
        public String url;
        public String file_size;
    }
}
