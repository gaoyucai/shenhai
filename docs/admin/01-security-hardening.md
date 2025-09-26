目标
- 使用外部配置管理 JWT 密钥与过期时间
- 启用方法级权限控制（@PreAuthorize）
- 配置 CORS 以支持独立前端域名

变更点
- application.yml 增加 jwt 与 cors 配置
- JwtUtil 由静态工具改为 Bean，支持过期时间
- JwtFilter 注入 JwtUtil Bean 完成解析
- SecurityConfig 启用方法级鉴权、配置 CORS、放行 Swagger
- 为现有 Admin 控制器添加 @PreAuthorize 保护

接口与行为
- 保持 /api/admin/login 不变，返回 Bearer Token（新增过期）
- 其余 /api/admin/** 需携带 Authorization: Bearer <token>

