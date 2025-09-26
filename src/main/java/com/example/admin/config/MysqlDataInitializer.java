package com.example.admin.config;

import com.example.admin.modules.product.entity.Product;
import com.example.admin.modules.product.entity.ProductCategory;
import com.example.admin.modules.product.entity.ProductI18n;
import com.example.admin.modules.product.entity.Solution;
import com.example.admin.modules.company.entity.CompanyInfo;
import com.example.admin.modules.company.entity.TeamMember;
import com.example.admin.modules.i18n.entity.StaticTranslation;
import com.example.admin.modules.product.repo.ProductCategoryRepository;
import com.example.admin.modules.product.repo.ProductRepository;
import com.example.admin.modules.product.repo.ProductI18nRepository;
import com.example.admin.modules.product.repo.SolutionRepository;
import com.example.admin.modules.company.repo.CompanyInfoRepository;
import com.example.admin.modules.company.repo.TeamMemberRepository;
import com.example.admin.modules.i18n.repo.StaticTranslationRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
@Profile({"mysql","dev"})
public class MysqlDataInitializer implements CommandLineRunner {
    private final ProductCategoryRepository categoryRepo;
    private final ProductRepository productRepo;
    private final SolutionRepository solutionRepo;
    private final ProductI18nRepository productI18nRepo;
    private final CompanyInfoRepository companyInfoRepo;
    private final TeamMemberRepository teamMemberRepo;
    private final StaticTranslationRepository staticTranslationRepo;

    public MysqlDataInitializer(ProductCategoryRepository c,
                                ProductRepository p,
                                SolutionRepository s,
                                CompanyInfoRepository ci,
                                TeamMemberRepository tm,
                                StaticTranslationRepository st,
                                ProductI18nRepository pi18n) {
        this.categoryRepo = c;
        this.productRepo = p;
        this.solutionRepo = s;
        this.companyInfoRepo = ci;
        this.teamMemberRepo = tm;
        this.staticTranslationRepo = st;
        this.productI18nRepo = pi18n;
    }

    @Override
    public void run(String... args) {
        System.out.println("[mysql-seed] initializing seed data...");
        if (categoryRepo.count() == 0) {
            ProductCategory c1 = new ProductCategory();
            c1.setName("Hall Effect Sensors"); c1.setSlug("hall-sensors"); c1.setDescription("Hall sensors category"); c1.setImage_url("/images/categories/hall-sensors.jpg"); c1.setSort_order(1);
            c1.setIs_active(true); c1.setIs_deleted(false);
            ProductCategory c2 = new ProductCategory();
            c2.setName("Current Sensors"); c2.setSlug("current-sensors"); c2.setDescription("Current sensors category"); c2.setImage_url("/images/categories/current-sensors.jpg"); c2.setSort_order(2);
            c2.setIs_active(true); c2.setIs_deleted(false);
            ProductCategory c3 = new ProductCategory();
            c3.setName("Charging Pile Sensors"); c3.setSlug("charging-pile-sensors"); c3.setDescription("EV charging infrastructure sensors"); c3.setImage_url("/images/categories/charging.jpg"); c3.setSort_order(3);
            c3.setIs_active(true); c3.setIs_deleted(false);
            ProductCategory c4 = new ProductCategory();
            c4.setName("Industrial Sensors"); c4.setSlug("industrial-sensors"); c4.setDescription("Sensors for industrial automation"); c4.setImage_url("/images/categories/industrial.jpg"); c4.setSort_order(4);
            c4.setIs_active(true); c4.setIs_deleted(false);
            ProductCategory c5 = new ProductCategory();
            c5.setName("Position Sensors"); c5.setSlug("position-sensors"); c5.setDescription("Rotary and linear position sensors"); c5.setImage_url("/images/categories/position.jpg"); c5.setSort_order(5);
            c5.setIs_active(true); c5.setIs_deleted(false);
            ProductCategory c6 = new ProductCategory();
            c6.setName("Speed Sensors"); c6.setSlug("speed-sensors"); c6.setDescription("Speed detection sensors"); c6.setImage_url("/images/categories/speed.jpg"); c6.setSort_order(6);
            c6.setIs_active(true); c6.setIs_deleted(false);
            ProductCategory c7 = new ProductCategory();
            c7.setName("Transformers"); c7.setSlug("transformers"); c7.setDescription("Current/voltage transformers"); c7.setImage_url("/images/categories/transformers.jpg"); c7.setSort_order(7);
            c7.setIs_active(true); c7.setIs_deleted(false);
            categoryRepo.saveAll(Arrays.asList(c1, c2, c3, c4, c5, c6, c7));
            System.out.println("[mysql-seed] categories inserted: 7");
        }
        // Ensure ~12 categories (idempotent by slug)
        String[][] desiredCategories = new String[][]{
                {"Hall Effect Sensors","hall-sensors","/images/categories/hall-sensors.jpg","1"},
                {"Current Sensors","current-sensors","/images/categories/current-sensors.jpg","2"},
                {"Charging Pile Sensors","charging-pile-sensors","/images/categories/charging.jpg","3"},
                {"Industrial Sensors","industrial-sensors","/images/categories/industrial.jpg","4"},
                {"Position Sensors","position-sensors","/images/categories/position.jpg","5"},
                {"Speed Sensors","speed-sensors","/images/categories/speed.jpg","6"},
                {"Transformers","transformers","/images/categories/transformers.jpg","7"},
                {"Automotive Sensors","automotive-sensors","/images/categories/automotive.jpg","8"},
                {"Battery Management","battery-management","/images/categories/bms.jpg","9"},
                {"Power Modules","power-modules","/images/categories/power.jpg","10"},
                {"HVAC Sensors","hvac-sensors","/images/categories/hvac.jpg","11"},
                {"Medical Sensors","medical-sensors","/images/categories/medical.jpg","12"}
        };
        int catInserted = 0;
        for (String[] c : desiredCategories){
            if (!categoryRepo.findBySlug(c[1]).isPresent()){
                ProductCategory nc = new ProductCategory();
                nc.setName(c[0]); nc.setSlug(c[1]); nc.setDescription(c[0] + " category"); nc.setImage_url(c[2]); nc.setSort_order(Integer.parseInt(c[3]));
                nc.setIs_active(true); nc.setIs_deleted(false);
                categoryRepo.save(nc); catInserted++;
            }
        }
        if (catInserted>0) System.out.println("[mysql-seed] categories ensured/inserted: " + catInserted);

        // Seed a few product i18n samples (idempotent by product+lang)
        try{
            productRepo.findBySlug("ht-1000").ifPresent(pr -> {
                ensureI18n(pr.getId(), "zh", "HT-1000 线性霍尔传感器", "高精度线性霍尔传感器", "适用于工业场景的高精度线性霍尔传感器。");
                ensureI18n(pr.getId(), "en", "HT-1000 Linear Hall Sensor", "Linear Hall sensor", "High-precision linear Hall sensor for industrial applications.");
                ensureI18n(pr.getId(), "ja", "HT-1000 リニアホールセンサ", "リニアホールセンサ", "産業用途向け高精度リニアホールセンサ。");
                ensureI18n(pr.getId(), "de", "HT-1000 Linear-Hall-Sensor", "Linearer Hall-Sensor", "Hochpräziser linearer Hall-Sensor für Industrieanwendungen.");
            });
            productRepo.findBySlug("cs-200").ifPresent(pr -> {
                ensureI18n(pr.getId(), "zh", "CS-200 电流传感器", "电流传感器", "具备隔离特性的电流传感器。");
                ensureI18n(pr.getId(), "en", "CS-200 Current Sensor", "Current sensor", "Galvanically isolated current sensor.");
                ensureI18n(pr.getId(), "ja", "CS-200 電流センサ", "電流センサ", "アイソレーション特性を備えた電流センサ。");
                ensureI18n(pr.getId(), "de", "CS-200 Stromsensor", "Stromsensor", "Galvanisch isolierter Stromsensor.");
            });
        }catch(Exception ignored){}

        if (productRepo.count() == 0) {
            Integer hallId = categoryRepo.findBySlug("hall-sensors").map(ProductCategory::getId).orElse(null);
            Integer currId = categoryRepo.findBySlug("current-sensors").map(ProductCategory::getId).orElse(null);
            Integer chgId = categoryRepo.findBySlug("charging-pile-sensors").map(ProductCategory::getId).orElse(null);
            Integer indId = categoryRepo.findBySlug("industrial-sensors").map(ProductCategory::getId).orElse(null);
            Integer posId = categoryRepo.findBySlug("position-sensors").map(ProductCategory::getId).orElse(null);
            Integer spdId = categoryRepo.findBySlug("speed-sensors").map(ProductCategory::getId).orElse(null);
            Integer tfmId = categoryRepo.findBySlug("transformers").map(ProductCategory::getId).orElse(null);
            Product p1 = new Product();
            p1.setCategory_id(hallId); p1.setName("HT-1000 Linear Hall Sensor"); p1.setSlug("ht-1000");
            p1.setDescription("High-precision linear Hall sensor for industrial applications.");
            p1.setImage_url("/images/products/ht-1000.jpg"); p1.setIs_featured(true);
            p1.setIs_active(true); p1.setIs_deleted(false);
            p1.setFeatures(Arrays.asList("High sensitivity","Wide temp range"));
            p1.setApplications(Arrays.asList("Industrial automation","Motor control"));

            Product p2 = new Product();
            p2.setCategory_id(currId); p2.setName("CS-200 Current Sensor"); p2.setSlug("cs-200");
            p2.setDescription("Accurate current sensing for EV charging and industrial power systems.");
            p2.setImage_url("/images/products/cs-200.jpg"); p2.setIs_featured(false);
            p2.setIs_active(true); p2.setIs_deleted(false);
            p2.setFeatures(Arrays.asList("Fast response","High accuracy"));
            p2.setApplications(Arrays.asList("EV charging","Power monitoring"));

            Product p3 = new Product();
            p3.setCategory_id(currId); p3.setName("CS-250 High Accuracy Sensor"); p3.setSlug("cs-250");
            p3.setDescription("Higher-accuracy current sensor for precision applications.");
            p3.setImage_url("/images/products/cs-250.jpg"); p3.setIs_featured(true);
            p3.setIs_active(true); p3.setIs_deleted(false);
            p3.setFeatures(Arrays.asList("0.5% accuracy","Low drift"));
            p3.setApplications(Arrays.asList("Metering","Battery management"));

            Product p4 = new Product();
            p4.setCategory_id(hallId); p4.setName("HT-1100 Angle Hall Sensor"); p4.setSlug("ht-1100");
            p4.setDescription("Angle sensing Hall sensor for robotics and automotive.");
            p4.setImage_url("/images/products/ht-1100.jpg"); p4.setIs_featured(false);
            p4.setIs_active(true); p4.setIs_deleted(false);
            p4.setFeatures(Arrays.asList("Angle detection","Low noise"));
            p4.setApplications(Arrays.asList("Robotics","Automotive"));

            Product p5 = new Product();
            p5.setCategory_id(chgId); p5.setName("CP-10 DC Fast Charge Sensor"); p5.setSlug("cp-10");
            p5.setDescription("Sensor for DC fast charging stations.");
            p5.setImage_url("/images/products/cp-10.jpg"); p5.setIs_featured(true);
            p5.setIs_active(true); p5.setIs_deleted(false);
            p5.setFeatures(Arrays.asList("High bandwidth","EMC robust"));
            p5.setApplications(Arrays.asList("DC fast charge","Charger monitoring"));

            Product p6 = new Product();
            p6.setCategory_id(indId); p6.setName("IS-30 Industrial Analog Sensor"); p6.setSlug("is-30");
            p6.setDescription("General purpose analog sensor for industrial use.");
            p6.setImage_url("/images/products/is-30.jpg"); p6.setIs_featured(false);
            p6.setIs_active(true); p6.setIs_deleted(false);
            p6.setFeatures(Arrays.asList("Low drift","Rugged"));
            p6.setApplications(Arrays.asList("PLC","Drives"));

            // extra products for coverage (ensure >=20)
            List<Product> extras = new ArrayList<>();
            extras.add(buildProduct(hallId, "HT-1200 Micro Hall", "ht-1200", "/images/products/ht-1200.jpg", true));
            extras.add(buildProduct(hallId, "HT-1300 Digital Hall", "ht-1300", "/images/products/ht-1300.jpg", false));
            extras.add(buildProduct(currId, "CS-300 Compact", "cs-300", "/images/products/cs-300.jpg", true));
            extras.add(buildProduct(currId, "CS-350 Bidirectional", "cs-350", "/images/products/cs-350.jpg", false));
            extras.add(buildProduct(chgId, "CP-20 AC Charge Sensor", "cp-20", "/images/products/cp-20.jpg", false));
            extras.add(buildProduct(indId, "IS-40 Industrial Digital", "is-40", "/images/products/is-40.jpg", false));
            extras.add(buildProduct(posId, "PS-10 Rotary Position", "ps-10", "/images/products/ps-10.jpg", true));
            extras.add(buildProduct(posId, "PS-20 Linear Position", "ps-20", "/images/products/ps-20.jpg", false));
            extras.add(buildProduct(spdId, "SS-10 Speed Pickup", "ss-10", "/images/products/ss-10.jpg", false));
            extras.add(buildProduct(spdId, "SS-20 Speed Hall", "ss-20", "/images/products/ss-20.jpg", true));
            extras.add(buildProduct(tfmId, "TF-10 CT", "tf-10", "/images/products/tf-10.jpg", false));
            extras.add(buildProduct(tfmId, "TF-20 PT", "tf-20", "/images/products/tf-20.jpg", false));

            List<Product> all = new ArrayList<>(Arrays.asList(p1, p2, p3, p4, p5, p6));
            all.addAll(extras);
            productRepo.saveAll(all);
            System.out.println("[mysql-seed] products inserted: " + all.size());
        }

        if (solutionRepo.count() == 0) {
            Solution s1 = new Solution();
            s1.setName("Charging Pile Solution"); s1.setSlug("charging-pile");
            s1.setTitle("充电桩应用与技术方案"); s1.setSubtitle("新能源汽车充电基础设施");
            s1.setDescription("DC快充/AC慢充的电流测量、漏电检测与绝缘监测方案汇总，含选型要点与案例。");
            s1.setImage_url("/images/solutions/charging-pile.jpg");
            s1.setFeatures(Arrays.asList("高精度电流测量","快速响应","宽温工作范围","EMC抗干扰"));
            s1.setApplications(Arrays.asList("直流快速充电桩","交流慢充设备"));
            s1.setIs_active(true); s1.setIs_deleted(false);
            s1.setIs_featured(true);

            Solution s2 = new Solution();
            s2.setName("Robotics Motion Control"); s2.setSlug("robotics-motion");
            s2.setTitle("机器人运动控制方案"); s2.setSubtitle("协作机器人/AGV");
            s2.setDescription("电机控制与位置反馈，面向机器人与移动平台。");
            s2.setImage_url("/images/solutions/robotics.jpg");
            s2.setFeatures(Arrays.asList("高带宽","低噪声"));
            s2.setApplications(Arrays.asList("工业机器人","AGV"));
            s2.setIs_active(true); s2.setIs_deleted(false);
            s2.setIs_featured(false);

            Solution s3 = new Solution();
            s3.setName("Industrial Automation"); s3.setSlug("industrial-auto");
            s3.setTitle("工业自动化传感方案"); s3.setSubtitle("PLC/变频/伺服");
            s3.setDescription("面向工业自动化的检测与控制。");
            s3.setImage_url("/images/solutions/industrial.jpg");
            s3.setFeatures(Arrays.asList("抗干扰","高可靠"));
            s3.setApplications(Arrays.asList("PLC","变频器"));
            s3.setIs_active(true); s3.setIs_deleted(false);
            s3.setIs_featured(false);

            Solution s4 = new Solution();
            s4.setName("Energy Storage"); s4.setSlug("energy-storage");
            s4.setTitle("储能监测方案"); s4.setSubtitle("BMS/EMS");
            s4.setDescription("电池管理与能量管理的关键测量。");
            s4.setImage_url("/images/solutions/storage.jpg");
            s4.setFeatures(Arrays.asList("高精度","安全性"));
            s4.setApplications(Arrays.asList("BMS","PCS"));
            s4.setIs_active(true); s4.setIs_deleted(false);
            s4.setIs_featured(false);

            Solution s5 = new Solution();
            s5.setName("Smart Grid"); s5.setSlug("smart-grid");
            s5.setTitle("智能电网测量"); s5.setSubtitle("配电/母线");
            s5.setDescription("面向电网的传感与测量。");
            s5.setImage_url("/images/solutions/grid.jpg");
            s5.setFeatures(Arrays.asList("宽量程","高线性"));
            s5.setApplications(Arrays.asList("配电柜","母线监测"));
            s5.setIs_active(true); s5.setIs_deleted(false);
            s5.setIs_featured(false);

            solutionRepo.saveAll(Arrays.asList(s1, s2, s3, s4, s5));
            System.out.println("[mysql-seed] solutions inserted: 5");
        }
        // Ensure ~10 solutions (idempotent by slug)
        String[][] desiredSolutions = new String[][]{
                {"Charging Pile Solution","charging-pile","充电桩应用与技术方案","新能源汽车充电基础设施","/images/solutions/charging-pile.jpg"},
                {"Robotics Motion Control","robotics-motion","机器人运动控制方案","协作机器人/AGV","/images/solutions/robotics.jpg"},
                {"Industrial Automation","industrial-auto","工业自动化传感方案","PLC/变频/伺服","/images/solutions/industrial.jpg"},
                {"Energy Storage","energy-storage","储能监测方案","BMS/EMS","/images/solutions/storage.jpg"},
                {"Smart Grid","smart-grid","智能电网测量","配电/母线","/images/solutions/grid.jpg"},
                {"Motor Control","motor-control","电机控制方案","伺服/变频/驱动","/images/solutions/motor.jpg"},
                {"HVAC Monitoring","hvac","暖通空调监测","楼宇能源管理","/images/solutions/hvac.jpg"},
                {"EV Battery","ev-battery","新能源汽车电池监测","BMS/充放电","/images/solutions/ev-battery.jpg"},
                {"PV Inverter","pv-inverter","光伏逆变器监测","MPPT/并网","/images/solutions/pv.jpg"},
                {"Medical Devices","medical-devices","医疗设备传感","影像/监护","/images/solutions/medical.jpg"}
        };
        int solInserted = 0;
        for (String[] s : desiredSolutions){
            if (!solutionRepo.findBySlug(s[1]).isPresent()){
                Solution so = new Solution();
                so.setName(s[0]); so.setSlug(s[1]); so.setTitle(s[2]); so.setSubtitle(s[3]);
                so.setDescription(s[2] + " - " + s[3]);
                so.setImage_url(s[4]);
                so.setFeatures(Arrays.asList("高精度","高可靠"));
                so.setApplications(Arrays.asList("工业","电力"));
                so.setIs_active(true); so.setIs_deleted(false);
                so.setIs_featured(false);
                solutionRepo.save(so); solInserted++;
            }
        }
        if (solInserted>0) System.out.println("[mysql-seed] solutions ensured/inserted: " + solInserted);

        if (companyInfoRepo.count() == 0) {
            CompanyInfo n1 = new CompanyInfo(); n1.setSection("company_name"); n1.setDisplayName("公司名称"); n1.setLang("zh"); n1.setPlatform("website"); n1.setContent("HallTech Solutions"); n1.setSort_order(1);
            CompanyInfo a1 = new CompanyInfo(); a1.setSection("about"); a1.setDisplayName("关于我们"); a1.setLang("zh"); a1.setPlatform("website"); a1.setContent("我们专注于霍尔传感器与电流传感器方案，服务全球客户。"); a1.setSort_order(2);
            CompanyInfo h1 = new CompanyInfo(); h1.setSection("history"); h1.setDisplayName("发展历程"); h1.setLang("zh"); h1.setPlatform("website"); h1.setContent("成立于 2012 年，持续投入研发，产品覆盖工业与新能源领域。"); h1.setSort_order(3);
            CompanyInfo v1 = new CompanyInfo(); v1.setSection("values"); v1.setDisplayName("价值观"); v1.setLang("zh"); v1.setPlatform("website"); v1.setContent(""); v1.setSort_order(4);
            CompanyInfo st = new CompanyInfo(); st.setSection("seo_title"); st.setDisplayName("SEO 标题"); st.setLang("zh"); st.setPlatform("website"); st.setContent("关于我们 - HallTech Solutions"); st.setSort_order(5);
            CompanyInfo sd = new CompanyInfo(); sd.setSection("seo_description"); sd.setDisplayName("SEO 描述"); sd.setLang("zh"); sd.setPlatform("website"); sd.setContent("了解 HallTech 的发展历程、愿景与团队。"); sd.setSort_order(6);
            companyInfoRepo.saveAll(Arrays.asList(n1, a1, h1, v1, st, sd));

            CompanyInfo ca = new CompanyInfo(); ca.setSection("contact_address"); ca.setDisplayName("联系地址"); ca.setLang("zh"); ca.setPlatform("website"); ca.setContent("上海市浦东新区张江高科技园区\\n创业大道88号创新中心A座20F"); ca.setSort_order(10);
            CompanyInfo cp = new CompanyInfo(); cp.setSection("contact_phone"); cp.setDisplayName("联系电话"); cp.setLang("zh"); cp.setPlatform("website"); cp.setContent("+86-21-8888 6666"); cp.setSort_order(11);
            CompanyInfo ce = new CompanyInfo(); ce.setSection("contact_email"); ce.setDisplayName("联系邮箱"); ce.setLang("zh"); ce.setPlatform("website"); ce.setContent("contact@halltech.com"); ce.setSort_order(12);
            CompanyInfo ch = new CompanyInfo(); ch.setSection("contact_hours"); ch.setDisplayName("工作时间"); ch.setLang("zh"); ch.setPlatform("website"); ch.setContent("周一至周五 09:00-18:00 (GMT+8)"); ch.setSort_order(13);
            companyInfoRepo.saveAll(Arrays.asList(ca, cp, ce, ch));
            System.out.println("[mysql-seed] company_info inserted: 6");
        }

        if (teamMemberRepo.count() == 0) {
            TeamMember t1 = new TeamMember(); t1.setName("Alice Zhang"); t1.setPosition("CEO"); t1.setBio("多年半导体行业经验"); t1.setSort_order(1);
            TeamMember t2 = new TeamMember(); t2.setName("Bob Li"); t2.setPosition("CTO"); t2.setBio("专注传感器与模拟前端设计"); t2.setSort_order(2);
            teamMemberRepo.saveAll(Arrays.asList(t1, t2));
            System.out.println("[mysql-seed] team_members inserted: 2");
        }

        if (staticTranslationRepo.findByLanguageCode("zh").isEmpty()) {
            List<StaticTranslation> zh = new ArrayList<>();
            zh.add(buildI18n("common.site_name", "zh", "HallTech 官网"));
            zh.add(buildI18n("nav.home", "zh", "首页"));
            zh.add(buildI18n("nav.products", "zh", "产品"));
            zh.add(buildI18n("nav.solutions", "zh", "方案"));
            zh.add(buildI18n("nav.about", "zh", "关于我们"));
            staticTranslationRepo.saveAll(zh);
            System.out.println("[mysql-seed] static_translations zh inserted: " + zh.size());
        }
        if (staticTranslationRepo.findByLanguageCode("en").isEmpty()) {
            List<StaticTranslation> en = new ArrayList<>();
            en.add(buildI18n("common.site_name", "en", "HallTech Official"));
            en.add(buildI18n("nav.home", "en", "Home"));
            en.add(buildI18n("nav.products", "en", "Products"));
            en.add(buildI18n("nav.solutions", "en", "Solutions"));
            en.add(buildI18n("nav.about", "en", "About"));
            staticTranslationRepo.saveAll(en);
            System.out.println("[mysql-seed] static_translations en inserted: " + en.size());
        }
        System.out.println("[mysql-seed] seeding done.");
    }

    private Product buildProduct(Integer categoryId, String name, String slug, String image, boolean featured){
        Product p = new Product();
        p.setCategory_id(categoryId);
        p.setName(name);
        p.setSlug(slug);
        p.setDescription(name + " description.");
        p.setImage_url(image);
        p.setIs_featured(featured);
        p.setIs_active(true);
        p.setIs_deleted(false);
        p.setFeatures(Arrays.asList("Feature A","Feature B"));
        p.setApplications(Arrays.asList("Application X","Application Y"));
        return p;
    }

    private StaticTranslation buildI18n(String key, String lang, String value) {
        StaticTranslation st = new StaticTranslation();
        st.setTranslationKey(key);
        st.setLanguageCode(lang);
        st.setTranslationValue(value);
        st.setContext("common");
        return st;
    }

    private void ensureI18n(Integer productId, String lang, String name, String shortDesc, String desc){
        if (productId == null) return;
        productI18nRepo.findByProductIdAndLang(productId, lang).orElseGet(() -> {
            ProductI18n i = new ProductI18n();
            i.setProductId(productId);
            i.setLang(lang);
            i.setName(name);
            i.setShort_description(shortDesc);
            i.setDescription(desc);
            return productI18nRepo.save(i);
        });
    }
}
