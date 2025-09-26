// modules/home/controller/HomepageController.java
package com.example.admin.modules.home.controller;

import com.example.admin.common.api.ApiResponse;
import com.example.admin.modules.product.entity.ProductCategory;
import com.example.admin.modules.product.repo.ProductCategoryRepository;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api")
public class HomepageController {
    private final ProductCategoryRepository categoryRepository;
    private final com.example.admin.modules.home.repo.HomepageConfigRepository cfgRepo;

    public HomepageController(ProductCategoryRepository categoryRepository,
                              com.example.admin.modules.home.repo.HomepageConfigRepository cfgRepo) {
        this.categoryRepository = categoryRepository; this.cfgRepo = cfgRepo;
    }

    @GetMapping("/homepage")
    public ApiResponse<HomepageData> getHomepage(
            @RequestParam(value = "lang", required = false) String lang,
            @RequestParam(value = "include_stats", required = false, defaultValue = "false") boolean includeStats
    ){
        HomepageData data = loadFromConfigOrDefault(lang);

        // 统一 LOGO：读取最近一次保存中的全局 company_assets（若存在），覆盖到当前语言
        CompanyAssets globalAssets = tryLoadGlobalCompanyAssets();
        if (globalAssets != null){
            if (data.company_assets == null) data.company_assets = new CompanyAssets();
            if (globalAssets.logo != null && !globalAssets.logo.isEmpty()) data.company_assets.logo = globalAssets.logo;
            if (globalAssets.logo_white != null && !globalAssets.logo_white.isEmpty()) data.company_assets.logo_white = globalAssets.logo_white;
            if (globalAssets.favicon != null && !globalAssets.favicon.isEmpty()) data.company_assets.favicon = globalAssets.favicon;
            if (globalAssets.og_image != null && !globalAssets.og_image.isEmpty()) data.company_assets.og_image = globalAssets.og_image;
        }
        // 全局：统一 Hero 与自定义方案背景图
        GlobalBackgrounds gbg = tryLoadGlobalBackgrounds();
        if (gbg != null){
            if (data.hero_section == null) data.hero_section = new HeroSection();
            if (gbg.hero_background != null && !gbg.hero_background.isEmpty()) data.hero_section.background_image = gbg.hero_background;
            if (data.custom_solutions == null) data.custom_solutions = new CustomSolutions();
            if (gbg.custom_background != null && !gbg.custom_background.isEmpty()) data.custom_solutions.background_image = gbg.custom_background;
        }


        // banners (mock)
        Banner b = new Banner();
        b.id = 1;
        b.title = "High-precision current sensors";
        b.subtitle = "Reliable performance for industrial applications";
        b.image_url = "/images/banner-current.jpg";
        b.mobile_image_url = null;
        b.is_active = true;
        b.order = 1;
        data.banners = Collections.singletonList(b);

        // 联动：若后台已配置 featured_categories（以 slug 为 id），则用当前类目表数据进行“水合”，保障名称/描述/图片与类目一致；
        // 若未配置则按类目排序回退前若干项。
        List<ProductCategory> allActiveCats = categoryRepository.findActiveOrdered();
        Map<String, ProductCategory> slugToCat = new LinkedHashMap<>();
        for (ProductCategory c : allActiveCats) slugToCat.put(c.getSlug(), c);

        if (data.featured_categories!=null && !data.featured_categories.isEmpty()){
            // 按保存顺序保留，并以 slug 匹配水合；若某 slug 已失效则跳过
            List<ProductCategoryDto> hydrated = new ArrayList<>();
            for (ProductCategoryDto fc : data.featured_categories){
                if (fc==null || fc.id==null) continue;
                ProductCategory c = slugToCat.get(fc.id);
                if (c==null) continue; // 已被禁用/删除则忽略
                ProductCategoryDto dto = new ProductCategoryDto();
                dto.id = c.getSlug();
                dto.name = c.getName();
                dto.description = c.getDescription();
                dto.image = c.getImage_url();
                dto.icon = fc.icon; // 允许保留手动配置的扩展字段
                dto.product_count = fc.product_count;
                dto.is_featured = Boolean.TRUE;
                dto.homepage_order = fc.homepage_order; // 保留保存时的顺序字段
                dto.seo_title = fc.seo_title;
                dto.seo_description = fc.seo_description;
                dto.featured_products = fc.featured_products==null? Collections.emptyList() : fc.featured_products;
                hydrated.add(dto);
            }
            // 若未显式提供 order，则根据出现顺序补齐
            int ord = 1;
            for (ProductCategoryDto dto : hydrated){ if (dto.homepage_order==null) dto.homepage_order = ord++; }
            data.featured_categories = hydrated;
        } else {
            // 未配置时，使用前若干个活跃类目作为回退
            List<ProductCategoryDto> featured = new ArrayList<>();
            for (ProductCategory c : allActiveCats) {
                ProductCategoryDto dto = new ProductCategoryDto();
                dto.id = c.getSlug(); dto.name = c.getName(); dto.description = c.getDescription(); dto.image = c.getImage_url();
                dto.icon = null; dto.product_count = null; dto.is_featured = false; dto.homepage_order = c.getSort_order();
                dto.seo_title = null; dto.seo_description = null; dto.featured_products = Collections.emptyList();
                featured.add(dto); if (featured.size() >= 6) break;
            }
            data.featured_categories = featured;
        }

        if (data.custom_solutions == null){
            data.custom_solutions = new CustomSolutions();
            data.custom_solutions.title = "Custom Sensor Solutions";
            data.custom_solutions.subtitle = "Tailored designs for your application";
            data.custom_solutions.cta_text = "Contact Us";
            data.custom_solutions.cta_link = "/contact";
            data.custom_solutions.background_image = "/images/custom-solutions-bg.jpg";
        }

        if (data.company_assets == null){
            data.company_assets = new CompanyAssets();
            data.company_assets.logo = "/images/logo.png";
            data.company_assets.logo_white = "/images/logo-white.png";
            data.company_assets.favicon = "/images/favicon.ico";
            data.company_assets.og_image = "/images/og-image.jpg";
        }

        // optional company stats
        if (includeStats){
            data.company_stats = new CompanyStats();
            data.company_stats.years_experience = 20;
            data.company_stats.sensors_deployed = "1000000+";
            data.company_stats.countries_served = "50+";
            data.company_stats.satisfied_customers = "10000+";
        }

        if (data.seo == null){
            data.seo = new Seo();
            data.seo.title = "HallTech Solutions - Homepage";
            data.seo.description = "Hall effect sensors, current sensors and custom solutions";
            data.seo.keywords = Arrays.asList("hall sensors", "current sensors", "industrial");
            data.seo.canonical_url = null;
        }

        if (data.footer == null){
            Footer f = new Footer();
            if ("zh".equalsIgnoreCase(lang)){
                f.company_name = "腾达国际贸易";
                f.copyright = "腾达国际贸易有限公司 版权所有";
            } else if ("ja".equalsIgnoreCase(lang)){
                f.company_name = "テンタ国際貿易";
                f.copyright = "テンタ国際貿易株式会社 版権所有";
            } else if ("de".equalsIgnoreCase(lang)){
                f.company_name = "Tengda International Trading";
                f.copyright = "Alle Rechte vorbehalten © Tengda International Trading";
            } else {
                f.company_name = "Tengda International Trading";
                f.copyright = "All rights reserved by Tengda International Trading";
            }
            data.footer = f;
        }

        return ApiResponse.ok(data, "Homepage data retrieved successfully");
    }

    @PostMapping("/homepage")
    public ApiResponse<HomepageData> updateHomepage(@RequestParam(value = "lang", required = false) String lang,
                                                    @RequestBody HomepageData body){
        try{
            java.util.List<com.example.admin.modules.home.entity.HomepageConfig> list = cfgRepo.findAll();
            com.example.admin.modules.home.entity.HomepageConfig cfg = list.isEmpty()? new com.example.admin.modules.home.entity.HomepageConfig() : list.get(list.size()-1);
            com.fasterxml.jackson.databind.ObjectMapper om = new com.fasterxml.jackson.databind.ObjectMapper();
            String json = cfg.getContent();
            java.util.Map<String,Object> root;
            if (json!=null && !json.isEmpty()){
                try { root = om.readValue(json, java.util.Map.class); }
                catch(Exception e){ root = new java.util.LinkedHashMap<>(); }
            } else { root = new java.util.LinkedHashMap<>(); }
            // 写入当前语言分支
            if (lang!=null && !lang.trim().isEmpty()){
                root.put(lang, om.convertValue(body, java.util.Map.class));
            } else {
                // 整体替换为默认结构
                root = om.convertValue(body, java.util.Map.class);
            }

            // 统一 LOGO 到所有语言分支：如果 body.company_assets 提供了 logo(或 logo_white 等)，同步到其它语言
            try {
                java.util.Map<String,Object> assetsMap = om.convertValue(body.company_assets, java.util.Map.class);
                if (assetsMap != null && !assetsMap.isEmpty()){
                    java.util.Set<String> keys = new java.util.LinkedHashSet<>(root.keySet());
                    // 若是扁平对象（无语言分支），也直接覆盖 company_assets
                    boolean hasLangBranches = keys.stream().anyMatch(k -> k!=null && ("zh".equals(k)||"en".equals(k)||"ja".equals(k)||"de".equals(k)));
                    if (hasLangBranches){
                        for (String k: keys){
                            Object branch = root.get(k);
                            if (!(branch instanceof java.util.Map)) continue;
                            java.util.Map<String,Object> bm = (java.util.Map<String,Object>) branch;
                            bm.put("company_assets", assetsMap);
                        }
                    } else {
                        root.put("company_assets", assetsMap);
                    }
                }
            } catch(Exception ignore){}
            cfg.setContent(om.writeValueAsString(root));
            cfg.setUpdatedAt(new java.sql.Timestamp(System.currentTimeMillis()));
            cfgRepo.save(cfg);
        }catch(Exception ignore){}
        return ApiResponse.ok(body, "Homepage updated");
    }

    // 获取某语言的默认（内置）首页配置，不读取数据库
    @GetMapping("/homepage/default")
    public ApiResponse<HomepageData> getDefault(@RequestParam(value = "lang", required = false) String lang){
        return ApiResponse.ok(buildDefault(lang), "Default homepage data");
    }

    // 将指定语言分支重置为默认值并保存到数据库
    @PostMapping("/homepage/reset")
    public ApiResponse<HomepageData> resetToDefault(@RequestParam(value = "lang", required = false) String lang){
        HomepageData def = buildDefault(lang);
        try{
            java.util.List<com.example.admin.modules.home.entity.HomepageConfig> list = cfgRepo.findAll();
            com.example.admin.modules.home.entity.HomepageConfig cfg = list.isEmpty()? new com.example.admin.modules.home.entity.HomepageConfig() : list.get(list.size()-1);
            com.fasterxml.jackson.databind.ObjectMapper om = new com.fasterxml.jackson.databind.ObjectMapper();
            String json = cfg.getContent();
            java.util.Map<String,Object> root;
            if (json!=null && !json.isEmpty()){
                try { root = om.readValue(json, java.util.Map.class); }
                catch(Exception e){ root = new java.util.LinkedHashMap<>(); }
            } else { root = new java.util.LinkedHashMap<>(); }
            if (lang!=null && !lang.trim().isEmpty()){
                root.put(lang, om.convertValue(def, java.util.Map.class));
            } else {
                root = om.convertValue(def, java.util.Map.class);
            }
            cfg.setContent(om.writeValueAsString(root));
            cfg.setUpdatedAt(new java.sql.Timestamp(System.currentTimeMillis()));
            cfgRepo.save(cfg);
        }catch(Exception ignore){}
        return ApiResponse.ok(def, "Homepage reset to default");
    }

    private HomepageData loadFromConfigOrDefault(String lang){
        try{
            java.util.List<com.example.admin.modules.home.entity.HomepageConfig> list = cfgRepo.findAll();
            if (!list.isEmpty()){
                String json = list.get(list.size()-1).getContent();
                if (json!=null && !json.isEmpty()){
                    com.fasterxml.jackson.databind.ObjectMapper om = new com.fasterxml.jackson.databind.ObjectMapper();
                    // 尝试语言分支结构 { zh: {...}, en: {...} }
                    java.util.Map<String,Object> root = null;
                    try { root = om.readValue(json, java.util.Map.class); } catch(Exception ignore){}
                    if (root!=null){
                        if (lang!=null){
                            if (root.containsKey(lang)){
                                return om.convertValue(root.get(lang), HomepageData.class);
                            } else {
                                // 指定了语言但分支不存在，返回该语言的本地化默认值
                                return buildDefault(lang);
                            }
                        }
                        // 未指定语言时，尝试直接反序列化为结构体
                        try { return om.convertValue(root, HomepageData.class); } catch(Exception ignore){}
                    }
                    return om.readValue(json, HomepageData.class);
                }
            }
        }catch(Exception ignore){}
        // Localized defaults when no config exists
        return buildDefault(lang);
    }

    private HomepageData buildDefault(String lang){
        String langCode = (lang==null? "en" : lang.trim().toLowerCase());
        HomepageData data = new HomepageData();
        data.hero_section = new HeroSection();
        data.hero_section.background_image = "/images/hero-bg.jpg";
        if ("zh".equals(langCode)){
            data.hero_section.title = "HallTech 官网";
            data.hero_section.subtitle = "霍尔传感器与电流传感器解决方案";
            data.hero_section.cta_buttons = Arrays.asList(new CtaButton("查看产品", "/products", "primary", "🔍"));
            data.custom_solutions = new CustomSolutions();
            data.custom_solutions.title = "定制化方案";
            data.custom_solutions.subtitle = "按需提供传感器与系统设计";
            data.custom_solutions.cta_text = "联系我们";
            data.custom_solutions.cta_link = "/contact";
            data.seo = new Seo();
            data.seo.title = "首页 - HallTech";
            data.seo.description = "霍尔与电流传感器方案";
            data.footer = new Footer();
            data.footer.company_name = "HallTech";
            data.footer.copyright = "© 2023 HallTech. All rights reserved.";
        } else if ("ja".equals(langCode)){
            data.hero_section.title = "HallTech 公式サイト";
            data.hero_section.subtitle = "ホール効果センサーと電流センサーのソリューション";
            data.hero_section.cta_buttons = Arrays.asList(new CtaButton("製品を見る", "/products", "primary", "🔍"));
            data.custom_solutions = new CustomSolutions();
            data.custom_solutions.title = "カスタムソリューション";
            data.custom_solutions.subtitle = "要件に応じた設計";
            data.custom_solutions.cta_text = "お問い合わせ";
            data.custom_solutions.cta_link = "/contact";
            data.seo = new Seo();
            data.seo.title = "ホーム - HallTech";
            data.seo.description = "ホール/電流センサーのソリューション";
            data.footer = new Footer();
            data.footer.company_name = "HallTech";
            data.footer.copyright = "© 2023 HallTech. All rights reserved.";
        } else if ("de".equals(langCode)){
            data.hero_section.title = "HallTech Offiziell";
            data.hero_section.subtitle = "Hall-Effekt- und Stromsensor-Lösungen";
            data.hero_section.cta_buttons = Arrays.asList(new CtaButton("Produkte ansehen", "/products", "primary", "🔍"));
            data.custom_solutions = new CustomSolutions();
            data.custom_solutions.title = "Individuelle Lösungen";
            data.custom_solutions.subtitle = "Sensor- und Systemdesign nach Bedarf";
            data.custom_solutions.cta_text = "Kontakt";
            data.custom_solutions.cta_link = "/contact";
            data.seo = new Seo();
            data.seo.title = "Startseite - HallTech";
            data.seo.description = "Hall- und Stromsensor-Lösungen";
            data.footer = new Footer();
            data.footer.company_name = "HallTech";
            data.footer.copyright = "© 2023 HallTech. All rights reserved.";
        } else {
            data.hero_section.title = "HallTech Solutions";
            data.hero_section.subtitle = "Advanced Hall effect sensors and solutions";
            data.hero_section.cta_buttons = Arrays.asList(new CtaButton("Explore Products", "/products", "primary", "🔍"));
            data.custom_solutions = new CustomSolutions();
            data.custom_solutions.title = "Custom Sensor Solutions";
            data.custom_solutions.subtitle = "Tailored designs for your application";
            data.custom_solutions.cta_text = "Contact Us";
            data.custom_solutions.cta_link = "/contact";
            data.seo = new Seo();
            data.seo.title = "Homepage - HallTech";
            data.seo.description = "Hall and current sensor solutions";
            data.footer = new Footer();
            data.footer.company_name = "HallTech";
            data.footer.copyright = "© 2023 HallTech. All rights reserved.";
        }
        return data;
    }

    // 从最近一次保存中尝试提取一个“全局” company_assets（用于全语言统一 LOGO）
    private CompanyAssets tryLoadGlobalCompanyAssets(){
        try{
            java.util.List<com.example.admin.modules.home.entity.HomepageConfig> list = cfgRepo.findAll();
            if (list.isEmpty()) return null;
            String json = list.get(list.size()-1).getContent();
            if (json==null || json.isEmpty()) return null;
            com.fasterxml.jackson.databind.ObjectMapper om = new com.fasterxml.jackson.databind.ObjectMapper();
            java.util.Map<String,Object> root = null;
            try { root = om.readValue(json, java.util.Map.class); } catch(Exception ignore){ return null; }
            if (root==null) return null;
            // 如果是分语言结构，扫描 zh/en/ja/de 分支，找出最新非空的 company_assets
            String[] langs = new String[]{"zh","en","ja","de"};
            for (String k : langs){
                Object branch = root.get(k);
                if (branch instanceof java.util.Map){
                    Object ca = ((java.util.Map)branch).get("company_assets");
                    if (ca!=null){
                        try { return om.convertValue(ca, CompanyAssets.class); } catch(Exception ignore){}
                    }
                }
            }
            // 如果是扁平结构，直接读取 company_assets
            Object ca = root.get("company_assets");
            if (ca!=null){
                try { return om.convertValue(ca, CompanyAssets.class); } catch(Exception ignore){}
            }
        }catch(Exception ignore){}
        return null;
    }

    // 读取最近保存的全局背景（若存在）
    private GlobalBackgrounds tryLoadGlobalBackgrounds(){
        try{
            java.util.List<com.example.admin.modules.home.entity.HomepageConfig> list = cfgRepo.findAll();
            if (list.isEmpty()) return null;
            String json = list.get(list.size()-1).getContent();
            if (json==null || json.isEmpty()) return null;
            com.fasterxml.jackson.databind.ObjectMapper om = new com.fasterxml.jackson.databind.ObjectMapper();
            java.util.Map<String,Object> root;
            try { root = om.readValue(json, java.util.Map.class); } catch(Exception ignore){ return null; }
            if (root==null) return null;
            String[] langs = new String[]{"zh","en","ja","de"};
            for (String k : langs){
                Object branch = root.get(k);
                if (branch instanceof java.util.Map){
                    java.util.Map b = (java.util.Map) branch;
                    Object hero = b.get("hero_section");
                    Object custom = b.get("custom_solutions");
                    String hb = null, cb = null;
                    if (hero instanceof java.util.Map){ Object bg = ((java.util.Map)hero).get("background_image"); if (bg!=null) hb = String.valueOf(bg); }
                    if (custom instanceof java.util.Map){ Object bg = ((java.util.Map)custom).get("background_image"); if (bg!=null) cb = String.valueOf(bg); }
                    if ((hb!=null && !hb.isEmpty()) || (cb!=null && !cb.isEmpty())){
                        GlobalBackgrounds g = new GlobalBackgrounds(); g.hero_background = hb; g.custom_background = cb; return g;
                    }
                }
            }
            // 扁平结构
            Object hero = root.get("hero_section");
            Object custom = root.get("custom_solutions");
            GlobalBackgrounds g = new GlobalBackgrounds();
            if (hero instanceof java.util.Map){ Object bg = ((java.util.Map)hero).get("background_image"); if (bg!=null) g.hero_background = String.valueOf(bg); }
            if (custom instanceof java.util.Map){ Object bg = ((java.util.Map)custom).get("background_image"); if (bg!=null) g.custom_background = String.valueOf(bg); }
            if (g.hero_background!=null || g.custom_background!=null) return g;
        }catch(Exception ignore){}
        return null;
    }

    private static class GlobalBackgrounds {
        public String hero_background;
        public String custom_background;
    }

    @SuppressWarnings("unchecked")
    private void applyHomepageOverlay(HomepageData data, Map<String,Object> payload){
        if (payload==null) return;
        Object hero = payload.get("hero_section"); if (hero instanceof Map){
            Map<String,Object> m = (Map<String,Object>) hero;
            if (data.hero_section==null) data.hero_section = new HeroSection();
            Object t = m.get("title"); if (t!=null) data.hero_section.title = String.valueOf(t);
            Object s = m.get("subtitle"); if (s!=null) data.hero_section.subtitle = String.valueOf(s);
            Object bg = m.get("background_image"); if (bg!=null) data.hero_section.background_image = String.valueOf(bg);
        }
        Object cs = payload.get("custom_solutions"); if (cs instanceof Map){
            Map<String,Object> m = (Map<String,Object>) cs;
            if (data.custom_solutions==null) data.custom_solutions = new CustomSolutions();
            Object t = m.get("title"); if (t!=null) data.custom_solutions.title = String.valueOf(t);
            Object s = m.get("subtitle"); if (s!=null) data.custom_solutions.subtitle = String.valueOf(s);
            Object ct = m.get("cta_text"); if (ct!=null) data.custom_solutions.cta_text = String.valueOf(ct);
            Object cl = m.get("cta_link"); if (cl!=null) data.custom_solutions.cta_link = String.valueOf(cl);
            Object bg = m.get("background_image"); if (bg!=null) data.custom_solutions.background_image = String.valueOf(bg);
        }
        Object seo = payload.get("seo"); if (seo instanceof Map){
            Map<String,Object> m = (Map<String,Object>) seo;
            if (data.seo==null) data.seo = new Seo();
            Object t = m.get("title"); if (t!=null) data.seo.title = String.valueOf(t);
            Object d = m.get("description"); if (d!=null) data.seo.description = String.valueOf(d);
        }
        Object banners = payload.get("banners"); if (banners instanceof List){ /* 可扩展：替换或合并 */ }
        Object featured = payload.get("featured_categories"); if (featured instanceof List){ /* 可扩展 */ }
    }

    // ===== DTOs aligned with OpenAPI =====
    public static class HomepageData {
        public HeroSection hero_section;
        public List<Banner> banners;
        public List<ProductCategoryDto> featured_categories;
        public CustomSolutions custom_solutions;
        public CompanyAssets company_assets;
        public CompanyStats company_stats;
        public Seo seo;
        public Footer footer;
    }

    public static class HeroSection {
        public String title;
        public String subtitle;
        public String background_image;
        public List<CtaButton> cta_buttons;
    }

    public static class CtaButton {
        public String text;
        public String link;
        public String type;
        public String icon;
        public CtaButton(){}
        public CtaButton(String text, String link, String type, String icon){
            this.text = text; this.link = link; this.type = type; this.icon = icon;
        }
    }

    public static class Banner {
        public Integer id;
        public String title;
        public String subtitle;
        public String image_url;
        public String mobile_image_url;
        public Boolean is_active;
        public Integer order;
    }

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
        public List<Object> featured_products;
    }

    public static class CustomSolutions {
        public String title;
        public String subtitle;
        public String cta_text;
        public String cta_link;
        public String background_image;
    }

    public static class CompanyAssets {
        public String logo;
        public String logo_white;
        public String favicon;
        public String og_image;
    }

    public static class CompanyStats {
        public Integer years_experience;
        public String sensors_deployed;
        public String countries_served;
        public String satisfied_customers;
    }

    public static class Seo {
        public String title;
        public String description;
        public List<String> keywords;
        public String canonical_url;
    }

    public static class Footer {
        public String company_name;
        public String copyright;
    }
}


