package com.example.admin.config;

import com.example.admin.common.api.ApiResponse;
import com.example.admin.modules.product.entity.Product;
import com.example.admin.modules.product.entity.ProductCategory;
import com.example.admin.modules.product.entity.ProductI18n;
import com.example.admin.modules.product.repo.ProductCategoryRepository;
import com.example.admin.modules.product.repo.ProductI18nRepository;
import com.example.admin.modules.product.repo.ProductRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/dev/seed")
@Profile("dev")
public class DevMaintenanceController {
    private final ProductRepository productRepo;
    private final ProductI18nRepository i18nRepo;
    private final ProductCategoryRepository categoryRepo;

    public DevMaintenanceController(ProductRepository pr, ProductI18nRepository ir, ProductCategoryRepository cr){
        this.productRepo = pr; this.i18nRepo = ir; this.categoryRepo = cr;
    }

    @PostMapping("/products")
    @Transactional
    public ApiResponse<Map<String,Object>> resetAndSeedProducts(@RequestParam(defaultValue = "10") int count){
        // delete all i18n then products
        i18nRepo.deleteAll();
        productRepo.deleteAll();

        List<ProductCategory> cats = categoryRepo.findAll();
        if (cats.isEmpty()){
            Map<String,Object> out = new LinkedHashMap<>();
            out.put("created", 0);
            out.put("message", "no categories available");
            return ApiResponse.ok(out);
        }

        String[] langs = new String[]{"zh","en","ja","de"};
        int created = 0;
        for (int i=1; i<=count; i++){
            Product p = new Product();
            ProductCategory c = cats.get((i-1) % cats.size());
            p.setCategory_id(c.getId());
            String slug = String.format("demo-%03d", i);
            p.setSlug(slug);
            p.setName("Demo Product " + i);
            p.setDescription("Demo description for product " + i);
            p.setImage_url("/images/products/demo-" + i + ".jpg");
            p.setIs_featured(i % 3 == 0);
            p.setIs_active(true);
            p.setIs_deleted(false);
            p.setSort_order(i);
            productRepo.save(p);

            for (String lang : langs){
                ProductI18n t = new ProductI18n();
                t.setProductId(p.getId());
                t.setLang(lang);
                switch (lang){
                    case "zh":
                        t.setName("演示产品"+i);
                        t.setShort_description("演示简介"+i);
                        t.setDescription("这是第"+i+"个演示产品的中文描述");
                        t.setSeo_title("演示产品"+i);
                        t.setSeo_description("中文SEO描述"+i);
                        break;
                    case "en":
                        t.setName("Demo Product "+i);
                        t.setShort_description("Demo short desc "+i);
                        t.setDescription("English description for demo product "+i);
                        t.setSeo_title("Demo Product "+i);
                        t.setSeo_description("English SEO desc "+i);
                        break;
                    case "ja":
                        t.setName("デモ製品"+i);
                        t.setShort_description("デモ概要"+i);
                        t.setDescription("これはデモ製品"+i+"の日本語説明です");
                        t.setSeo_title("デモ製品"+i);
                        t.setSeo_description("日本語SEO説明"+i);
                        break;
                    case "de":
                        t.setName("Demo Produkt "+i);
                        t.setShort_description("Demo Kurzbeschreibung "+i);
                        t.setDescription("Deutsche Beschreibung für Demoprodukt "+i);
                        t.setSeo_title("Demo Produkt "+i);
                        t.setSeo_description("Deutsche SEO Beschreibung "+i);
                        break;
                }
                i18nRepo.save(t);
            }
            created++;
        }
        Map<String,Object> out = new LinkedHashMap<>();
        out.put("created", created);
        return ApiResponse.ok(out);
    }
}
