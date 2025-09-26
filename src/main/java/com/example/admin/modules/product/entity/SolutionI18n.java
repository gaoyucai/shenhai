package com.example.admin.modules.product.entity;

import com.example.admin.converters.SolutionDocumentListConverter;
import lombok.Data;

import javax.persistence.*;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

@Data
@Entity
@Table(name = "solution_i18n", uniqueConstraints = {
        @UniqueConstraint(name = "uk_solution_lang", columnNames = {"solution_id", "lang"})
})
public class SolutionI18n {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "solution_id", nullable = false)
    private Integer solutionId;

    @Column(nullable = false, length = 10)
    private String lang;

    @Column(length = 200)
    private String name;

    @Column(length = 255)
    private String title;

    @Column(length = 255)
    private String subtitle;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(columnDefinition = "TEXT")
    private String detailed_content;

    @Column(length = 255)
    private String seo_title;

    @Column(length = 1000)
    private String seo_description;

    @Convert(converter = SolutionDocumentListConverter.class)
    @Column(columnDefinition = "TEXT")
    private List<SolutionDocument> documents = new ArrayList<>();

    @Version
    private Long version;

    private Timestamp created_at;
    private Timestamp updated_at;
}
