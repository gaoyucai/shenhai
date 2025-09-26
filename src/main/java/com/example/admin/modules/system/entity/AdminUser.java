// modules/system/entity/AdminUser.java
package com.example.admin.modules.system.entity;

import lombok.Data;
import com.fasterxml.jackson.annotation.JsonIgnore;
import javax.persistence.*;
import java.sql.Timestamp;

@Data
@Entity @Table(name="admin_users")
public class AdminUser {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Integer id;
    @Column(nullable=false,unique=true,length=50) private String username;
    @Column(nullable=false,unique=true,length=100) private String email;
    @JsonIgnore
    @Column(nullable=false,length=255) private String password_hash;
    private String full_name;
    @Column(columnDefinition="ENUM('super_admin','admin','editor','viewer')", nullable=false)
    private String role="viewer";
    @Column(name = "is_active")
    private Boolean isActive = true;
    private Timestamp last_login;
    private Timestamp created_at; private Timestamp updated_at;
}
