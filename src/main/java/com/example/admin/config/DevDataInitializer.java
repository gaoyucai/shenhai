package com.example.admin.config;

import com.example.admin.modules.product.entity.Product;
import com.example.admin.modules.product.entity.ProductCategory;
import com.example.admin.modules.product.entity.Solution;
import com.example.admin.modules.company.entity.CompanyInfo;
import com.example.admin.modules.company.entity.TeamMember;
import com.example.admin.modules.i18n.entity.StaticTranslation;
import com.example.admin.modules.product.repo.ProductCategoryRepository;
import com.example.admin.modules.product.repo.ProductRepository;
import com.example.admin.modules.product.repo.SolutionRepository;
import com.example.admin.modules.company.repo.CompanyInfoRepository;
import com.example.admin.modules.company.repo.TeamMemberRepository;
import com.example.admin.modules.i18n.repo.StaticTranslationRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
@Profile("dev")
public class DevDataInitializer implements CommandLineRunner {
    private final ProductCategoryRepository categoryRepo;
    private final ProductRepository productRepo;
    private final SolutionRepository solutionRepo;
    @Value("${app.seed.enabled:true}")
    private boolean seedEnabled;

    private final CompanyInfoRepository companyInfoRepo;
    private final TeamMemberRepository teamMemberRepo;
    private final StaticTranslationRepository staticTranslationRepo;

    private final ApplicationContext applicationContext;

    public DevDataInitializer(ProductCategoryRepository c, ProductRepository p, SolutionRepository s,
                              CompanyInfoRepository ci, TeamMemberRepository tm, StaticTranslationRepository st,
                              ApplicationContext applicationContext){
        this.categoryRepo=c; this.productRepo=p; this.solutionRepo=s; this.companyInfoRepo=ci; this.teamMemberRepo=tm; this.staticTranslationRepo=st; this.applicationContext = applicationContext;
    }

    @Override
    public void run(String... args) {
        if (!seedEnabled) return;
        if (categoryRepo.count() == 0) {
            ProductCategory c1 = new ProductCategory();
            c1.setName("Hall Effect Sensors"); c1.setSlug("hall-sensors"); c1.setDescription("Hall sensors category"); c1.setImage_url("/images/categories/hall-sensors.jpg"); c1.setSort_order(1);
            ProductCategory c2 = new ProductCategory();
            c2.setName("Current Sensors"); c2.setSlug("current-sensors"); c2.setDescription("Current sensors category"); c2.setImage_url("/images/categories/current-sensors.jpg"); c2.setSort_order(2);
            categoryRepo.saveAll(Arrays.asList(c1,c2));
        }

        if (productRepo.count() == 0) {
            Integer hallId = categoryRepo.findBySlug("hall-sensors").map(ProductCategory::getId).orElse(null);
            Integer currId = categoryRepo.findBySlug("current-sensors").map(ProductCategory::getId).orElse(null);
            Product p1 = new Product();
            p1.setCategory_id(hallId); p1.setName("HT-1000 Linear Hall Sensor"); p1.setSlug("ht-1000");
            p1.setDescription("High-precision linear Hall sensor for industrial applications.");
            p1.setImage_url("/images/products/ht-1000.jpg"); p1.setIs_featured(true);
            p1.setFeatures(Arrays.asList("High sensitivity","Wide temp range","Low noise","Stable output"));
            p1.setApplications(Arrays.asList("Industrial automation","Motor control","Position sensing"));
            Map<String,String> p1Specs = new LinkedHashMap<>();
            p1Specs.put("Supply Voltage", "3.3V to 24V");
            p1Specs.put("Operating Temperature", "-40°C to 125°C");
            p1Specs.put("Sensitivity", "2.0 mV/Gauss");
            p1.setSpecifications(p1Specs);
            p1.setGallery(Arrays.asList("/images/products/ht-1000-1.jpg","/images/products/ht-1000-2.jpg"));

            Product p2 = new Product();
            p2.setCategory_id(currId); p2.setName("CS-200 Current Sensor"); p2.setSlug("cs-200");
            p2.setDescription("Accurate current sensing for EV charging and industrial power systems.");
            p2.setImage_url("/images/products/cs-200.jpg"); p2.setIs_featured(false);
            p2.setFeatures(Arrays.asList("Fast response","High accuracy","Low drift"));
            p2.setApplications(Arrays.asList("EV charging","Power monitoring","Inverter protection"));
            Map<String,String> p2Specs = new LinkedHashMap<>();
            p2Specs.put("Rated Current", "200A");
            p2Specs.put("Accuracy", "±1% FS");
            p2Specs.put("Isolation Voltage", "2.5kVrms");
            p2.setSpecifications(p2Specs);
            p2.setGallery(Arrays.asList("/images/products/cs-200-1.jpg"));

            Product p3 = new Product();
            p3.setCategory_id(currId); p3.setName("CS-250 High Accuracy Sensor"); p3.setSlug("cs-250");
            p3.setDescription("Higher-accuracy current sensor for precision applications.");
            p3.setImage_url("/images/products/cs-250.jpg"); p3.setIs_featured(true);
            p3.setFeatures(Arrays.asList("0.5% accuracy","Low drift","Low offset"));
            p3.setApplications(Arrays.asList("Metering","Battery management","Test equipment"));
            Map<String,String> p3Specs = new LinkedHashMap<>();
            p3Specs.put("Rated Current", "250A");
            p3Specs.put("Accuracy", "±0.5% FS");
            p3Specs.put("Bandwidth", "100kHz");
            p3.setSpecifications(p3Specs);

            Product p4 = new Product();
            p4.setCategory_id(hallId); p4.setName("HT-1100 Angle Hall Sensor"); p4.setSlug("ht-1100");
            p4.setDescription("Angle sensing Hall sensor for robotics and automotive.");
            p4.setImage_url("/images/products/ht-1100.jpg"); p4.setIs_featured(false);
            p4.setFeatures(Arrays.asList("Angle detection","Low noise","High linearity"));
            p4.setApplications(Arrays.asList("Robotics","Automotive","Joystick"));
            Map<String,String> p4Specs = new LinkedHashMap<>();
            p4Specs.put("Angle Range", "0-360°");
            p4Specs.put("Resolution", "0.1°");
            p4Specs.put("Output", "Analog / PWM");
            p4.setSpecifications(p4Specs);

            productRepo.saveAll(Arrays.asList(p1,p2,p3,p4));
        }

        if (solutionRepo.count() == 0) {
            Solution s1 = new Solution();
            s1.setName("Charging Pile Solution"); s1.setSlug("charging-pile");
            s1.setTitle("充电桩应用与技术方案"); s1.setSubtitle("新能源汽车充电基础设施");
            s1.setDescription("DC快充/AC慢充的电流测量、漏电检测与绝缘监测方案汇总，含选型要点与案例。");
            s1.setImage_url("/images/solutions/charging-pile.jpg");
            s1.setFeatures(Arrays.asList("高精度电流测量","快速响应","宽温工作范围","EMC抗干扰"));
            s1.setApplications(Arrays.asList("直流快速充电桩","交流慢充设备"));
            s1.setIs_featured(true);
            Solution s2 = new Solution();
            s2.setName("Robotics Motion Control"); s2.setSlug("robotics-motion");
            s2.setTitle("机器人运动控制方案"); s2.setSubtitle("协作机器人/AGV");
            s2.setDescription("电机控制与位置反馈，面向机器人与移动平台。");
            s2.setImage_url("/images/solutions/robotics.jpg");
            s2.setFeatures(Arrays.asList("高带宽","低噪声"));
            s2.setApplications(Arrays.asList("工业机器人","AGV"));
            s2.setIs_featured(false);
            solutionRepo.saveAll(Arrays.asList(s1,s2));
        }

        if (companyInfoRepo.count() == 0) {
            CompanyInfo n1 = new CompanyInfo(); n1.setSection("company_name"); n1.setDisplayName("公司名称"); n1.setLang("zh"); n1.setPlatform("website"); n1.setContent("HallTech Solutions"); n1.setSort_order(1);
            CompanyInfo a1 = new CompanyInfo(); a1.setSection("about"); a1.setDisplayName("关于我们"); a1.setLang("zh"); a1.setPlatform("website"); a1.setContent("我们专注于霍尔传感器与电流传感器方案，服务全球客户。"); a1.setSort_order(2);
            CompanyInfo h1 = new CompanyInfo(); h1.setSection("history"); h1.setDisplayName("发展历程"); h1.setLang("zh"); h1.setPlatform("website"); h1.setContent("成立于 2012 年，持续投入研发，产品覆盖工业与新能源领域。"); h1.setSort_order(3);
            CompanyInfo v1 = new CompanyInfo(); v1.setSection("values"); v1.setDisplayName("价值观"); v1.setLang("zh"); v1.setPlatform("website"); v1.setContent(""); v1.setSort_order(4);
            CompanyInfo st = new CompanyInfo(); st.setSection("seo_title"); st.setDisplayName("SEO 标题"); st.setLang("zh"); st.setPlatform("website"); st.setContent("关于我们 - HallTech Solutions"); st.setSort_order(5);
            CompanyInfo sd = new CompanyInfo(); sd.setSection("seo_description"); sd.setDisplayName("SEO 描述"); sd.setLang("zh"); sd.setPlatform("website"); sd.setContent("了解 HallTech 的发展历程、愿景与团队。"); sd.setSort_order(6);
            companyInfoRepo.saveAll(Arrays.asList(n1,a1,h1,v1,st,sd));

            CompanyInfo ca = new CompanyInfo(); ca.setSection("contact_address"); ca.setDisplayName("联系地址"); ca.setLang("zh"); ca.setPlatform("website"); ca.setContent("上海市浦东新区张江高科技园区\\n创业大道88号创新中心A座20F"); ca.setSort_order(10);
            CompanyInfo cp = new CompanyInfo(); cp.setSection("contact_phone"); cp.setDisplayName("联系电话"); cp.setLang("zh"); cp.setPlatform("website"); cp.setContent("+86-21-8888 6666"); cp.setSort_order(11);
            CompanyInfo ce = new CompanyInfo(); ce.setSection("contact_email"); ce.setDisplayName("联系邮箱"); ce.setLang("zh"); ce.setPlatform("website"); ce.setContent("contact@halltech.com"); ce.setSort_order(12);
            CompanyInfo ch = new CompanyInfo(); ch.setSection("contact_hours"); ch.setDisplayName("工作时间"); ch.setLang("zh"); ch.setPlatform("website"); ch.setContent("周一至周五 09:00-18:00 (GMT+8)"); ch.setSort_order(13);
            companyInfoRepo.saveAll(Arrays.asList(ca, cp, ce, ch));
        }

        if (teamMemberRepo.count() == 0) {
            TeamMember t1 = new TeamMember(); t1.setName("Alice Zhang"); t1.setPosition("CEO"); t1.setBio("多年半导体行业经验"); t1.setSort_order(1);
            TeamMember t2 = new TeamMember(); t2.setName("Bob Li"); t2.setPosition("CTO"); t2.setBio("专注传感器与模拟前端设计"); t2.setSort_order(2);
            teamMemberRepo.saveAll(Arrays.asList(t1,t2));
        }

        if (staticTranslationRepo.findByLanguageCode("zh").isEmpty()) {
            List<StaticTranslation> zh = new ArrayList<>();
            zh.add(buildI18n("common.site_name", "zh", "HallTech 官网"));
            zh.add(buildI18n("nav.home", "zh", "首页"));
            zh.add(buildI18n("nav.products", "zh", "产品"));
            zh.add(buildI18n("nav.solutions", "zh", "方案"));
            zh.add(buildI18n("nav.about", "zh", "关于我们"));
            staticTranslationRepo.saveAll(zh);
        }
        if (staticTranslationRepo.findByLanguageCode("en").isEmpty()) {
            List<StaticTranslation> en = new ArrayList<>();
            en.add(buildI18n("common.site_name", "en", "HallTech Official"));
            en.add(buildI18n("nav.home", "en", "Home"));
            en.add(buildI18n("nav.products", "en", "Products"));
            en.add(buildI18n("nav.solutions", "en", "Solutions"));
            en.add(buildI18n("nav.about", "en", "About"));
            staticTranslationRepo.saveAll(en);
        }

        // 初始化首页配置（中英文）
        try{
            com.example.admin.modules.home.repo.HomepageConfigRepository cfgRepo = applicationContext.getBean(com.example.admin.modules.home.repo.HomepageConfigRepository.class);
            if (cfgRepo.count()==0){
                java.util.Map<String,Object> zh = new java.util.LinkedHashMap<>();
                java.util.Map<String,Object> enCfg = new java.util.LinkedHashMap<>();
                zh.put("hero_section", new java.util.LinkedHashMap<String,Object>(){{ put("title","中文首页标题"); put("subtitle","中文副标题"); put("background_image","/images/hero-bg.jpg"); }});
                zh.put("custom_solutions", new java.util.LinkedHashMap<String,Object>(){{ put("title","中文方案标题"); put("subtitle","中文方案副标题"); put("cta_text","联系我们"); put("cta_link","/contact"); }});
                zh.put("seo", new java.util.LinkedHashMap<String,Object>(){{ put("title","中文SEO标题"); put("description","中文SEO描述"); }});
                enCfg.put("hero_section", new java.util.LinkedHashMap<String,Object>(){{ put("title","Home Title"); put("subtitle","Home Subtitle"); put("background_image","/images/hero-bg.jpg"); }});
                enCfg.put("custom_solutions", new java.util.LinkedHashMap<String,Object>(){{ put("title","Solutions Title"); put("subtitle","Solutions Subtitle"); put("cta_text","Contact Us"); put("cta_link","/contact"); }});
                enCfg.put("seo", new java.util.LinkedHashMap<String,Object>(){{ put("title","SEO Title"); put("description","SEO Description"); }});
                java.util.Map<String,Object> root = new java.util.LinkedHashMap<>();
                root.put("zh", zh); root.put("en", enCfg);
                com.fasterxml.jackson.databind.ObjectMapper om = new com.fasterxml.jackson.databind.ObjectMapper();
                com.example.admin.modules.home.entity.HomepageConfig cfg = new com.example.admin.modules.home.entity.HomepageConfig();
                cfg.setContent(om.writeValueAsString(root));
                cfg.setUpdatedAt(new java.sql.Timestamp(System.currentTimeMillis()));
                cfgRepo.save(cfg);
            }
        }catch(Exception ignore){}

        // 邮件路由不做默认初始化，按需手动添加
    }

    private StaticTranslation buildI18n(String key, String lang, String value){
        StaticTranslation st = new StaticTranslation();
        st.setTranslationKey(key);
        st.setLanguageCode(lang);
        st.setTranslationValue(value);
        st.setContext("common");
        return st;
    }
}
