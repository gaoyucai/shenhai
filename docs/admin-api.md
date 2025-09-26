# 后台管理系统接口清单（/api/admin/*）

说明
- 认证：除登录外，其余接口均需携带 JWT（Authorization: Bearer <token>）。
- 返回：统一使用 ApiResponse<T>。
- 分页参数：page 从 1 开始；size 默认 20。

## 1) 认证与账号

### 登录
- POST /api/admin/login
- Body: { username, password, captchaId?, captchaAnswer? }
- Resp: { token, user }

### 个人信息
- GET /api/admin/profile
- PUT /api/admin/profile  更新邮箱/姓名
- POST /api/admin/change-password  修改密码

### 管理员用户管理（仅 super_admin）
- GET /api/admin/users?page=&size=&q=&role=&active=
- POST /api/admin/users  创建
- PUT /api/admin/users/{id}  更新
- PUT /api/admin/users/{id}/password  重置密码
- PUT /api/admin/users/{id}/status?active=true|false  启用/禁用

## 2) 类目管理
- GET /api/admin/categories?page=&size=&q=&active=&sort=field,asc|desc
- POST /api/admin/categories  创建
- PUT /api/admin/categories/{id}  更新
- DELETE /api/admin/categories/{id}  软删
- GET /api/admin/categories/trash  回收站列表
- PUT /api/admin/categories/{id}/restore  还原
- DELETE /api/admin/categories/{id}/purge  物理删除
- PUT /api/admin/categories/batch/status?active=true|false  批量启用/禁用

## 3) 产品管理
- GET /api/admin/products?page=&size=&q=&active=&featured=&sort=field,asc|desc
- POST /api/admin/products  创建
- PUT /api/admin/products/{id}  更新
- DELETE /api/admin/products/{id}  软删
- GET /api/admin/products/trash  回收站
- PUT /api/admin/products/{id}/restore  还原
- DELETE /api/admin/products/{id}/purge  物理删除
- PUT /api/admin/products/batch/status?active=true|false  批量启用/禁用
- PUT /api/admin/products/batch/featured?featured=true|false  批量精选

## 4) 解决方案管理
- GET /api/admin/solutions?page=&size=&q=&active=&sort=field,asc|desc
- POST /api/admin/solutions  创建
- PUT /api/admin/solutions/{id}  更新
- DELETE /api/admin/solutions/{id}  软删
- GET /api/admin/solutions/trash  回收站
- PUT /api/admin/solutions/{id}/restore  还原
- DELETE /api/admin/solutions/{id}/purge  物理删除
- PUT /api/admin/solutions/batch/status?active=true|false  批量启用/禁用
- PUT /api/admin/solutions/{id}/products  维护方案-产品关联（Body: [productId,...]）

## 5) 国际化静态文案
- GET /api/admin/i18n/statics?page=&size=&lang=&context=
- POST /api/admin/i18n/statics  创建
- PUT /api/admin/i18n/statics/{id}  更新
- DELETE /api/admin/i18n/statics/{id}  删除

## 6) 公司信息与团队
- GET /api/admin/company/info?page=&size=
- POST /api/admin/company/info  创建
- PUT /api/admin/company/info/{id}  更新
- DELETE /api/admin/company/info/{id}  删除
- GET /api/admin/company/team?page=&size=
- POST /api/admin/company/team  创建
- PUT /api/admin/company/team/{id}  更新
- DELETE /api/admin/company/team/{id}  删除

## 7) 报价/线索（如有接入）
- GET /api/admin/quotes?page=&size=&status=
- PUT /api/admin/quotes/{id}/status?status=...  更新状态
- PUT /api/admin/quotes/{id}  更新明细

## 8) 邮件路由
- GET /api/admin/mail/routes?page=&size=&region=&active=&sortBy=&order=
- POST /api/admin/mail/routes  创建（region, owner, to_emails, cc_emails?, bcc_emails?, is_active?, description?）
- PUT /api/admin/mail/routes/{id}  更新
- DELETE /api/admin/mail/routes/{id}  删除

## 9) 系统运维
- POST /api/admin/system/cache/clear  清理缓存（可选参数 caches[]）

备注
- 所有创建/更新接口均为 JSON Body；返回统一 ApiResponse。
- 若需补充“首页 Banner/公司资产/公司统计”等后台入口，可在此文档扩展新章节。

---

# 首页接口（公共 + 配置保存）

> 这两个接口不在 /api/admin 前缀下，但与首页展示/后台“首页配置”直接相关。

- GET /api/homepage?lang=zh|en|de|ja&include_stats=true|false
  - 读取对应语言的首页数据（Hero、自定义方案、SEO、精选类目等）。
  - 精选类目来自“类目管理”；include_stats=true 时返回固定统计数据。

- POST /api/homepage?lang=zh|en|de|ja
  - 保存对应语言的首页配置。
  - Body：HomepageData（hero_section、custom_solutions、seo 等字段）。
