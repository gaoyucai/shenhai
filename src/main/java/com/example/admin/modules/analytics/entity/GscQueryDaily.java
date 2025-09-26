package com.example.admin.modules.analytics.entity;

import lombok.Data;
import javax.persistence.*;
import java.sql.Date;

@Data
@Entity
@Table(name = "gsc_query_daily", indexes = {
        @Index(name = "idx_gsc_query_date", columnList = "stat_date"),
        @Index(name = "idx_gsc_query_query", columnList = "query_text")
})
public class GscQueryDaily {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Integer id;
    @Column(nullable = false) private Date stat_date;
    @Column(length=512, nullable = false) private String query_text;
    private Integer clicks; private Integer impressions;
    private Double ctr; private Double position;
}

