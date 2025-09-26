// modules/company/entity/CompanyInfo.java
package com.example.admin.modules.company.entity;

import lombok.Data;

import javax.persistence.*;
import javax.persistence.PrePersist;
import javax.persistence.PreUpdate;
import java.sql.Timestamp;

@Data
@Entity @Table(name="company_info", uniqueConstraints=@UniqueConstraint(name="unique_section_lang_platform", columnNames={"section","lang","platform"}))
public class CompanyInfo {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Integer id;
    @Column(nullable=false,length=50) private String section;
    @Column(name = "display_name", length = 100) private String displayName;
    @Column(length = 20) private String lang;
    @Column(length = 50) private String platform;
    private String title;
    @Column(columnDefinition="TEXT") private String content;
    @Column(columnDefinition="JSON") private String additional_data; // 简化：直接存 JSON 字符串
    private Integer sort_order = 0;
    private Boolean is_active = true;
    private Boolean is_deleted = false;
    @Version private Long version;
    private Timestamp updated_at;

    @PrePersist
    @PreUpdate
    public void fillDefaults(){
        if (this.lang == null || this.lang.trim().isEmpty()) {
            this.lang = "zh";
        }
        if (this.platform == null || this.platform.trim().isEmpty()) {
            this.platform = "website";
        }
        if (this.displayName == null || this.displayName.trim().isEmpty()) {
            this.displayName = this.section;
        }
        this.updated_at = new Timestamp(System.currentTimeMillis());
    }
}
