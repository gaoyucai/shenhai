// modules/product/entity/Product.java
package com.example.admin.modules.product.entity;

import com.example.admin.converters.JsonListConverter;
import com.example.admin.converters.JsonMapConverter;
import lombok.Data;

import javax.persistence.*;
import java.sql.Timestamp;
import java.util.*;

@Data
@Entity @Table(name="products", indexes={
        @Index(name="idx_products_active", columnList="is_active"),
        @Index(name="idx_products_deleted", columnList="is_deleted"),
        @Index(name="idx_products_sort", columnList="sort_order")
})
public class Product {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Integer id;

    @Column(nullable=false) private Integer category_id;
    @Column(nullable=false,length=200) private String name;
    @Column(nullable=false,unique=true,length=200) private String slug;

    @Column(columnDefinition="TEXT") private String description;
    @Column(columnDefinition="TEXT") private String detailed_description;
    private String image_url;

    // 定价信息（前台用于展示，可选）
    private Double price;
    private String currency;

    @Convert(converter=JsonListConverter.class)
    @Column(columnDefinition="VARCHAR(2000)") private List<String> gallery = new ArrayList<>();

    @Convert(converter=JsonMapConverter.class)
    @Column(columnDefinition="VARCHAR(4000)") private Map<String,String> specifications = new LinkedHashMap<>();

    @Convert(converter=JsonListConverter.class)
    @Column(columnDefinition="VARCHAR(2000)") private List<String> features = new ArrayList<>();

    @Convert(converter=JsonListConverter.class)
    @Column(columnDefinition="VARCHAR(2000)") private List<String> applications = new ArrayList<>();

    private Boolean is_featured=false;
    private Integer sort_order=0;
    private Boolean is_active=true;
    private Boolean is_deleted=false;
    @Version private Long version;
    private Timestamp created_at;
    private Timestamp updated_at;
}
