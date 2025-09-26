package com.example.admin.modules.analytics.entity;

import lombok.Data;
import javax.persistence.*;
import java.sql.Date;

@Data
@Entity
@Table(name = "gsc_page_daily", indexes = {
        @Index(name = "idx_gsc_page_date", columnList = "stat_date"),
        @Index(name = "idx_gsc_page_url", columnList = "page_url")
})
public class GscPageDaily {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Integer id;
    @Column(nullable = false) private Date stat_date;
    @Column(length=512, nullable = false) private String page_url;
    private Integer clicks; private Integer impressions;
    private Double ctr; private Double position;
}

