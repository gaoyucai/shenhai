package com.example.admin.modules.analytics.entity;

import lombok.Data;
import javax.persistence.*;
import java.sql.Timestamp;

@Data
@Entity
@Table(name = "analytics_ingestion_logs", indexes = {
        @Index(name = "idx_ing_started_at", columnList = "started_at")
})
public class AnalyticsIngestionLog {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Integer id;
    private Timestamp started_at; private Timestamp finished_at;
    private Integer days; private String modules = "all";
    private String status; // running/success/partial/error
    @Column(length = 1000) private String message;
    private Integer ga_overview_count = 0;
    private Integer ga_channels_count = 0;
    private Integer ga_content_count = 0;
    private Integer gsc_queries_count = 0;
    private Integer gsc_pages_count = 0;
    private String triggered_by;
}

