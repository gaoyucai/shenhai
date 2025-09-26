# 数据库表结构和样例数据

本文档根据项目后端代码中的 JPA 实体类自动生成，旨在提供数据库表结构、字段说明和样例数据。

## 1. 分析 (Analytics)

### `gsc_page_daily`

存储来自 Google Search Console 的页面每日统计数据。

| 字段名 | 数据类型 | 说明 | 样例数据 |
| --- | --- | --- | --- |
| `id` | `Integer` | 主键 | `1` |
| `stat_date` | `Date` | 统计日期 | `2025-09-25` |
| `page_url` | `String(512)` | 页面 URL | `/products/some-product` |
| `clicks` | `Integer` | 点击次数 | `150` |
| `impressions` | `Integer` | 展示次数 | `3000` |
| `ctr` | `Double` | 点击率 | `0.05` |
| `position` | `Double` | 平均排名 | `3.5` |

### `ga_daily_summary`

存储来自 Google Analytics 的每日流量摘要。

| 字段名 | 数据类型 | 说明 | 样例数据 |
| --- | --- | --- | --- |
| `id` | `Integer` | 主键 | `1` |
| `stat_date` | `Date` | 统计日期 | `2025-09-25` |
| `users` | `Integer` | 用户数 | `1200` |
| `sessions` | `Integer` | 会话数 | `1500` |
| `engaged_sessions` | `Integer` | 互动会话数 | `900` |
| `engagement_rate` | `Double` | 互动率 | `0.6` |
| `avg_session_duration` | `Double` | 平均会话时长 (秒) | `180.5` |
| `bounce_rate` | `Double` | 跳出率 | `0.4` |

### `analytics_ingestion_logs`

记录分析数据导入任务的日志。

| 字段名 | 数据类型 | 说明 | 样例数据 |
| --- | --- | --- | --- |
| `id` | `Integer` | 主键 | `1` |
| `started_at` | `Timestamp` | 开始时间 | `2025-09-26 10:00:00` |
| `finished_at` | `Timestamp` | 结束时间 | `2025-09-26 10:05:00` |
| `days` | `Integer` | 导入天数 | `7` |
| `modules` | `String` | 导入模块 | `ga, gsc` |
| `status` | `String` | 状态 (running/success/error) | `success` |
| `message` | `String(1000)` | 结果信息 | `Import completed successfully.` |
| `triggered_by`| `String` | 触发者 | `cron_job` |

### `gsc_query_daily`

存储来自 Google Search Console 的搜索词每日统计。

| 字段名 | 数据类型 | 说明 | 样例数据 |
| --- | --- | --- | --- |
| `id` | `Integer` | 主键 | `1` |
| `stat_date` | `Date` | 统计日期 | `2025-09-25` |
| `query_text` | `String(512)` | 搜索查询词 | `best industrial laser` |
| `clicks` | `Integer` | 点击次数 | `50` |
| `impressions` | `Integer` | 展示次数 | `1000` |
| `ctr` | `Double` | 点击率 | `0.05` |
| `position` | `Double` | 平均排名 | `2.1` |

### `ga_channel_daily`

存储来自 Google Analytics 的每日渠道流量数据。

| 字段名 | 数据类型 | 说明 | 样例数据 |
| --- | --- | --- | --- |
| `id` | `Integer` | 主键 | `1` |
| `stat_date` | `Date` | 统计日期 | `2025-09-25` |
| `source` | `String(100)` | 来源 | `google` |
| `medium` | `String(100)` | 媒介 | `cpc` |
| `campaign` | `String(150)` | 广告系列 | `fall_promo` |
| `users` | `Integer` | 用户数 | `300` |
| `sessions` | `Integer` | 会话数 | `350` |
| `conversions` | `Integer` | 转化次数 | `15` |

### `ga_landing_daily`

存储来自 Google Analytics 的每日着陆页流量数据。

| 字段名 | 数据类型 | 说明 | 样例数据 |
| --- | --- | --- | --- |
| `id` | `Integer` | 主键 | `1` |
| `stat_date` | `Date` | 统计日期 | `2025-09-25` |
| `landing_page` | `String(512)` | 着陆页路径 | `/solutions/automation` |
| `users` | `Integer` | 用户数 | `80` |
| `sessions` | `Integer` | 会话数 | `95` |
| `conversions` | `Integer` | 转化次数 | `5` |

## 2. 国际化 (i18n)

### `static_translations`

存储网站静态文本的翻译。

| 字段名 | 数据类型 | 说明 | 样例数据 |
| --- | --- | --- | --- |
| `id` | `Integer` | 主键 | `1` |
| `translation_key` | `String(200)` | 翻译键 | `home.hero.title` |
| `language_code` | `String(5)` | 语言代码 | `en` |
| `translation_value` | `String(TEXT)` | 翻译值 | `Welcome to Our Website` |
| `platform` | `String(40)` | 平台 (website/admin) | `website` |
| `is_active` | `Boolean` | 是否激活 | `true` |

## 3. 公司信息 (Company)

### `company_info`

存储公司介绍、关于我们等分块信息。

| 字段名 | 数据类型 | 说明 | 样例数据 |
| --- | --- | --- | --- |
| `id` | `Integer` | 主键 | `1` |
| `section` | `String(50)` | 板块标识 | `about_us_history` |
| `lang` | `String(20)` | 语言 | `zh` |
| `platform` | `String(50)` | 平台 | `website` |
| `title` | `String` | 标题 | `我们的历史` |
| `content` | `String(TEXT)` | 内容 | `公司成立于2000年...` |
| `is_active` | `Boolean` | 是否激活 | `true` |

### `team_members`

存储团队成员信息。

| 字段名 | 数据类型 | 说明 | 样例数据 |
| --- | --- | --- | --- |
| `id` | `Integer` | 主键 | `1` |
| `name` | `String(100)` | 姓名 | `张三` |
| `position` | `String` | 职位 | `首席执行官` |
| `bio` | `String(TEXT)` | 个人简介 | `拥有20年行业经验...` |
| `avatar_url` | `String` | 头像URL | `/uploads/avatars/zhangsan.jpg` |
| `is_active` | `Boolean` | 是否在职 | `true` |

## 4. 系统 (System)

### `admin_users`

存储后台管理员用户信息。

| 字段名 | 数据类型 | 说明 | 样例数据 |
| --- | --- | --- | --- |
| `id` | `Integer` | 主键 | `1` |
| `username` | `String(50)` | 用户名 | `superadmin` |
| `email` | `String(100)` | 邮箱 | `admin@example.com` |
| `password_hash` | `String(255)` | 加密密码 | `...` |
| `role` | `String(ENUM)` | 角色 (super_admin/admin/editor) | `super_admin` |
| `is_active` | `Boolean` | 是否激活 | `true` |

## 5. 产品 (Product)

### `product_categories`

存储产品分类。

| 字段名 | 数据类型 | 说明 | 样例数据 |
| --- | --- | --- | --- |
| `id` | `Integer` | 主键 | `1` |
| `name` | `String(100)` | 分类名称 | `激光切割机` |
| `slug` | `String(100)` | URL Slug | `laser-cutting-machines` |
| `description` | `String(TEXT)` | 描述 | `用于金属和非金属材料的高精度切割。` |
| `sort_order` | `Integer` | 排序 | `10` |
| `is_active` | `Boolean` | 是否激活 | `true` |

### `products`

存储产品信息。

| 字段名 | 数据类型 | 说明 | 样例数据 |
| --- | --- | --- | --- |
| `id` | `Integer` | 主键 | `101` |
| `category_id` | `Integer` | 分类ID | `1` |
| `name` | `String(200)` | 产品名称 | `F-3015 光纤激光切割机` |
| `slug` | `String(200)` | URL Slug | `f-3015-fiber-laser-cutter` |
| `description` | `String(TEXT)` | 简短描述 | `高功率，适用于大规模工业生产。` |
| `specifications`| `Map<String,String>` | 规格 (JSON) | `{"power": "6000W", "cutting_area": "3000x1500mm"}` |
| `is_featured` | `Boolean` | 是否推荐 | `true` |
| `is_active` | `Boolean` | 是否上架 | `true` |

### `product_i18n`

存储产品的多语言内容。

| 字段名 | 数据类型 | 说明 | 样例数据 |
| --- | --- | --- | --- |
| `id` | `Integer` | 主键 | `1` |
| `product_id` | `Integer` | 产品ID | `101` |
| `lang` | `String(10)` | 语言代码 | `en` |
| `name` | `String(200)` | 产品名称 (英文) | `F-3015 Fiber Laser Cutter` |
| `description` | `String(TEXT)` | 描述 (英文) | `High power, suitable for large-scale industrial production.` |
| `seo_title` | `String(255)` | SEO 标题 | `High-Power Fiber Laser Cutter F-3015 | Manufacturer` |

### `solutions`

存储解决方案信息。

| 字段名 | 数据类型 | 说明 | 样例数据 |
| --- | --- | --- | --- |
| `id` | `Integer` | 主键 | `1` |
| `name` | `String(200)` | 解决方案名称 | `汽车零部件自动化生产线` |
| `slug` | `String(200)` | URL Slug | `automotive-parts-automation` |
| `title` | `String` | 页面大标题 | `提升效率：汽车零部件自动化解决方案` |
| `description` | `String(TEXT)` | 简短描述 | `集成机器人、视觉系统和激光技术的完整生产线。` |
| `is_active` | `Boolean` | 是否发布 | `true` |

### `solution_i18n`

存储解决方案的多语言内容。

| 字段名 | 数据类型 | 说明 | 样例数据 |
| --- | --- | --- | --- |
| `id` | `Integer` | 主键 | `1` |
| `solution_id` | `Integer` | 解决方案ID | `1` |
| `lang` | `String(10)` | 语言代码 | `en` |
| `name` | `String(200)` | 解决方案名称 (英文) | `Automated Production Line for Automotive Parts` |
| `title` | `String` | 页面大标题 (英文) | `Boost Efficiency: Automotive Parts Automation Solution` |

### `solution_products`

关联解决方案和产品。

| 字段名 | 数据类型 | 说明 | 样例数据 |
| --- | --- | --- | --- |
| `id` | `Integer` | 主键 | `1` |
| `solution_id` | `Integer` | 解决方案ID | `1` |
| `product_id` | `Integer` | 产品ID | `101` |
| `sort_order` | `Integer` | 排序 | `1` |

## 6. 表单 (Form)

### `quote_requests`

存储客户的询价请求。

| 字段名 | 数据类型 | 说明 | 样例数据 |
| --- | --- | --- | --- |
| `id` | `Integer` | 主键 | `1` |
| `company_name` | `String(200)` | 公司名称 | `ABC 制造有限公司` |
| `contact_person`| `String(100)` | 联系人 | `李经理` |
| `email` | `String(100)` | 邮箱 | `li.manager@abcmfg.com` |
| `product_category`| `String(100)` | 感兴趣的产品 | `激光切割机` |
| `quantity` | `String(100)` | 需求数量 | `2台` |
| `status` | `String(ENUM)` | 状态 (new/quoted/won) | `new` |
| `utm_source` | `String` | 流量来源 | `google` |

### `contact_submissions`

存储来自联系我们页面的提交信息。

| 字段名 | 数据类型 | 说明 | 样例数据 |
| --- | --- | --- | --- |
| `id` | `Integer` | 主键 | `1` |
| `name` | `String(100)` | 姓名 | `王五` |
| `email` | `String(100)` | 邮箱 | `wangwu@email.com` |
| `subject` | `String` | 主题 | `寻求合作` |
| `message` | `String(TEXT)` | 留言内容 | `你好，我们希望...` |
| `status` | `String(ENUM)` | 状态 (new/replied/resolved) | `new` |
| `lang` | `String(20)` | 提交页面语言 | `zh` |

## 7. 邮件 (Mail)

### `mail_routes`

配置邮件路由规则，用于将不同区域或类型的邮件发送给指定的负责人。

| 字段名 | 数据类型 | 说明 | 样例数据 |
| --- | --- | --- | --- |
| `id` | `Integer` | 主键 | `1` |
| `region` | `String(80)` | 区域 (如 china, us, europe) | `china` |
| `position` | `String(120)`| 职位/职能 | `销售经理` |
| `to_emails` | `String(1000)`| 收件人邮箱 (逗号分隔) | `sales.cn@example.com` |
| `owner` | `String(120)`| 负责人 | `张三` |
| `is_active` | `Boolean` | 是否激活 | `true` |

## 8. 首页配置 (Homepage)

### `homepage_config`

存储首页模块化内容的配置，通常为 JSON 格式。

| 字段名 | 数据类型 | 说明 | 样例数据 |
| --- | --- | --- | --- |
| `id` | `Integer` | 主键 | `1` |
| `content` | `String(8000)` | JSON 字符串，定义首页布局和内容 | `{"hero": {"title": "...", "image": "..."}, "featured_products": [101, 105]}` |
| `updated_at` | `Timestamp` | 最后更新时间 | `2025-09-26 11:00:00` |
