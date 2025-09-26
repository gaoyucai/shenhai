package com.example.admin.modules.mail.entity;

import lombok.Data;

import javax.persistence.*;
import java.sql.Timestamp;

@Data
@Entity
@Table(name = "mail_routes", indexes = {
        @Index(name = "idx_region", columnList = "region"),
        @Index(name = "idx_region_active", columnList = "region,is_active")
})
public class MailRoute {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, length = 80)
    private String region; // 例如 china、us、europe、japan 或自定义

    @Column(name = "position", length = 120)
    private String position; // 职位（如：销售经理、技术支持等）

    @Column(name = "to_emails", length = 1000)
    private String toEmails; // 多个收件人以逗号分隔

    @Column(name = "owner", length = 120)
    private String owner; // 负责人姓名

    @Column(name = "cc_emails", length = 1000)
    private String ccEmails; // 可选

    @Column(name = "bcc_emails", length = 1000)
    private String bccEmails; // 可选

    @Column(name = "is_active")
    private Boolean isActive = true;

    @Column(name = "description", length = 255)
    private String description;

    @Column(name = "updated_at")
    private Timestamp updatedAt;
}


