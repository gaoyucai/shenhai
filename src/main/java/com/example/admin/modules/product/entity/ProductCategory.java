// modules/product/entity/ProductCategory.java
package com.example.admin.modules.product.entity;

import lombok.Data;
import javax.persistence.*;
import java.sql.Timestamp;

@Data
@Entity @Table(name="product_categories", indexes={
        @Index(name="idx_categories_active", columnList="is_active"),
        @Index(name="idx_categories_deleted", columnList="is_deleted"),
        @Index(name="idx_categories_sort", columnList="sort_order")
})
public class ProductCategory {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Integer id;
    @Column(nullable=false,length=100) private String name;
    @Column(nullable=false, unique=true, length=100) private String slug;
    @Column(columnDefinition="TEXT") private String description;
    private String image_url;
    private Integer sort_order = 0;
    private Boolean is_active = true;
    private Boolean is_deleted = false;
    @Version private Long version;
    private Timestamp created_at;
    private Timestamp updated_at;
}
