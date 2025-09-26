// config/InitDataRunner.java
package com.example.admin.config;

import com.example.admin.modules.system.entity.AdminUser;
import com.example.admin.modules.system.repo.AdminUserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.sql.Timestamp;

@Configuration
public class InitDataRunner implements CommandLineRunner {
    private final AdminUserRepository repo;
    private final BCryptPasswordEncoder encoder;
    private final String initUser;
    private final String initEmail;
    private final String initPass;

    public InitDataRunner(AdminUserRepository repo,
                          BCryptPasswordEncoder encoder,
                          @Value("${app.init.super-admin.username:admin}") String initUser,
                          @Value("${app.init.super-admin.email:admin@example.com}") String initEmail,
                          @Value("${app.init.super-admin.password:admin123}") String initPass) {
        this.repo = repo; this.encoder = encoder; this.initUser = initUser; this.initEmail = initEmail; this.initPass = initPass;
    }

    @Override
    public void run(String... args) {
        if (repo.count() == 0) {
            AdminUser u = new AdminUser();
            u.setUsername(initUser);
            u.setEmail(initEmail);
            u.setPassword_hash(encoder.encode(initPass));
            u.setRole("super_admin");
            u.setIsActive(true);
            Timestamp now = new Timestamp(System.currentTimeMillis());
            u.setCreated_at(now); u.setUpdated_at(now);
            repo.save(u);
            System.out.println("[init] Created default super admin: " + initUser);
        }
    }
}

