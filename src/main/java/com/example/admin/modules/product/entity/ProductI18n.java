package com.example.admin.modules.product.entity;

import com.example.admin.converters.ProductI18nDocumentListConverter;
import lombok.Data;

import javax.persistence.*;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

@Data
@Entity
@Table(name = "product_i18n", uniqueConstraints = {
        @UniqueConstraint(name = "uk_product_lang", columnNames = {"product_id", "lang"})
})
public class ProductI18n {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "product_id", nullable = false)
    private Integer productId;

    @Column(nullable = false, length = 10)
    private String lang; // zh | en | ja | de

    @Column(length = 200)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String short_description;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(columnDefinition = "TEXT")
    private String detailed_description;

    @Column(length = 255)
    private String seo_title;

    @Column(length = 1000)
    private String seo_description;

    @Convert(converter = ProductI18nDocumentListConverter.class)
    @Column(columnDefinition = "TEXT")
    private List<ProductI18nDocument> documents = new ArrayList<>();

    @Version
    private Long version;

    private Timestamp created_at;
    private Timestamp updated_at;
}
