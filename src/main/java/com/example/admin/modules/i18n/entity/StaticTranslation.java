// modules/i18n/entity/StaticTranslation.java
package com.example.admin.modules.i18n.entity;

import lombok.Data;
import javax.persistence.*;
import javax.persistence.PrePersist;
import javax.persistence.PreUpdate;
import java.sql.Timestamp;

@Data
@Entity
@Table(name="static_translations", uniqueConstraints=@UniqueConstraint(name="unique_key_lang_platform", columnNames={"translation_key","language_code","platform"}))
public class StaticTranslation {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Integer id;
    @Column(name="translation_key", nullable=false, length=200) private String translationKey;
    @Column(name="language_code", nullable=false, length=5) private String languageCode;
    @Column(name="translation_value", columnDefinition="TEXT") private String translationValue;
    private String context;
    @Column(name="display_name", length=120) private String displayName;
    @Column(length = 40) private String platform;
    @Column(name="is_active") private Boolean isActive = true;
    private Boolean is_deleted=false;
    @Version private Long version;
    private Timestamp created_at; private Timestamp updated_at;

    @PrePersist
    public void prePersist(){
        if (this.created_at == null) {
            this.created_at = new Timestamp(System.currentTimeMillis());
        }
        fillDefaults();
    }

    @PreUpdate
    public void preUpdate(){
        fillDefaults();
    }

    private void fillDefaults(){
        long now = System.currentTimeMillis();
        this.updated_at = new Timestamp(now);
        if (this.languageCode == null || this.languageCode.trim().isEmpty()) {
            this.languageCode = "zh";
        }
        if (this.platform == null || this.platform.trim().isEmpty()) {
            this.platform = "website";
        }
        if (this.displayName == null || this.displayName.trim().isEmpty()) {
            this.displayName = this.translationKey;
        }
        if (this.isActive == null) {
            this.isActive = Boolean.TRUE;
        }
    }
}
