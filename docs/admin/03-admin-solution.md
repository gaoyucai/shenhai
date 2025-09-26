目标
- 提供解决方案（Solution）后台 CRUD
- 维护 解决方案-产品 关联（SolutionProduct）

接口
- GET /api/admin/solutions?page=&size=
- POST /api/admin/solutions
- PUT /api/admin/solutions/{id}
- DELETE /api/admin/solutions/{id}
- PUT /api/admin/solutions/{id}/products  （提交 productId 列表，按顺序保存）

权限
- 需要 admin 或 super_admin

