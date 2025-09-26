目标
- 提供报价请求（QuoteRequest）后台管理接口：分页、状态流转、分配、报价金额

接口
- GET /api/admin/quotes?page=&size=&status=
- PUT /api/admin/quotes/{id}/status?status=
- PUT /api/admin/quotes/{id} （可更新 assigned_to、quoted_amount、internal_notes 等）

权限
- 需要 admin 或 super_admin

