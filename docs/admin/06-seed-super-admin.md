目标
- 启动时自动初始化一个超级管理员（若不存在）

实现
- 新增 CommandLineRunner，从环境变量或配置读取初始用户名/邮箱/密码
- 仅在 admin_users 表无任何记录时插入

默认
- 用户名：admin  邮箱：admin@example.com  角色：super_admin
- 密码需通过 BCrypt 生成哈希

