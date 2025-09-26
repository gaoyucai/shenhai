// security/AdminUserDetailsService.java
package com.example.admin.security;

import com.example.admin.modules.system.entity.AdminUser;
import com.example.admin.modules.system.repo.AdminUserRepository;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

@Service
public class AdminUserDetailsService implements UserDetailsService {
    private final AdminUserRepository repo;
    public AdminUserDetailsService(AdminUserRepository r){ this.repo=r; }
    @Override public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        AdminUser u = repo.findByUsernameAndIsActiveTrue(username).orElseThrow(()->new UsernameNotFoundException("用户不存在"));
        return org.springframework.security.core.userdetails.User
                .withUsername(u.getUsername())
                .password(u.getPassword_hash())
                .authorities(u.getRole()) // 简化：直接用 role 作为 authority
                .accountLocked(!u.getIsActive())
                .build();
    }
}