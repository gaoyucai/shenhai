package com.example.admin.modules.analytics.entity;

import lombok.Data;
import javax.persistence.*;
import java.sql.Date;

@Data
@Entity
@Table(name = "ga_landing_daily", indexes = {
        @Index(name = "idx_ga_landing_date", columnList = "stat_date"),
        @Index(name = "idx_ga_landing_page", columnList = "landing_page")
})
public class GaLandingDaily {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Integer id;
    @Column(nullable = false) private Date stat_date;
    @Column(length=512) private String landing_page;
    private Integer users; private Integer sessions; private Integer conversions;
}

