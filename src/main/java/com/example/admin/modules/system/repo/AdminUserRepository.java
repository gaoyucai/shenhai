// com/example/admin/modules/system/repo/AdminUserRepository.java
package com.example.admin.modules.system.repo;

import com.example.admin.modules.system.entity.AdminUser;
import org.springframework.data.jpa.repository.*;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface AdminUserRepository extends JpaRepository<AdminUser, Integer>, JpaSpecificationExecutor<AdminUser> {
    Optional<AdminUser> findByUsernameAndIsActiveTrue(String username);
}
