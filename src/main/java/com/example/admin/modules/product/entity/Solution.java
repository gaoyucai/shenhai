// modules/product/entity/Solution.java
package com.example.admin.modules.product.entity;

import com.example.admin.converters.JsonListConverter;
import com.example.admin.converters.SolutionDocumentListConverter;
import lombok.Data;
import javax.persistence.*;
import java.sql.Timestamp;
import java.util.*;

@Data
@Entity @Table(name="solutions", indexes={
        @Index(name="idx_solutions_active", columnList="is_active"),
        @Index(name="idx_solutions_deleted", columnList="is_deleted"),
        @Index(name="idx_solutions_sort", columnList="sort_order")
})
public class Solution {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Integer id;
    @Column(nullable=false,length=200) private String name;
    @Column(nullable=false,unique=true,length=200) private String slug;
    private String title;
    private String subtitle;
    @Column(columnDefinition="TEXT") private String description;
    @Column(columnDefinition="TEXT") private String detailed_content;
    private String image_url;

    @Convert(converter=JsonListConverter.class) @Column(columnDefinition="TEXT") private List<String> gallery = new ArrayList<>();
    @Convert(converter=JsonListConverter.class) @Column(columnDefinition="VARCHAR(2000)") private List<String> features = new ArrayList<>();
    @Convert(converter=JsonListConverter.class) @Column(columnDefinition="VARCHAR(2000)") private List<String> applications = new ArrayList<>();
    @Convert(converter=JsonListConverter.class) @Column(columnDefinition="VARCHAR(2000)") private List<String> key_benefits = new ArrayList<>();
    @Convert(converter=JsonListConverter.class) @Column(columnDefinition="VARCHAR(2000)") private List<String> target_industries = new ArrayList<>();

    @Convert(converter = SolutionDocumentListConverter.class)
    @Column(columnDefinition = "TEXT")
    private List<SolutionDocument> documents = new ArrayList<>();

    private Integer sort_order=0;
    @Column(name="is_featured")
    private Boolean is_featured=false;
    private Boolean is_active=true;
    private Boolean is_deleted=false;
    @Version private Long version;
    private Timestamp created_at;
    private Timestamp updated_at;
}
