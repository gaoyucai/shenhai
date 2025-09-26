package com.example.admin.modules.home.entity;

import lombok.Data;
import javax.persistence.*;
import java.sql.Timestamp;

@Data
@Entity
@Table(name = "homepage_config")
public class HomepageConfig {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "content", columnDefinition = "VARCHAR(8000)")
    private String content; // JSON string

    @Column(name = "updated_at")
    private Timestamp updatedAt;
}


