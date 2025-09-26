package com.example.admin.modules.analytics.entity;

import lombok.Data;
import javax.persistence.*;
import java.sql.Date;

@Data
@Entity
@Table(name = "ga_daily_summary", indexes = {
        @Index(name = "idx_ga_daily_date", columnList = "stat_date")
})
public class GaDailySummary {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Integer id;
    @Column(nullable = false) private Date stat_date; // 统计日期

    private Integer users; private Integer sessions; private Integer engaged_sessions;
    private Double engagement_rate; private Double avg_session_duration; private Double bounce_rate;
}

