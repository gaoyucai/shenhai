package com.example.admin.modules.analytics.entity;

import lombok.Data;
import javax.persistence.*;
import java.sql.Date;

@Data
@Entity
@Table(name = "ga_channel_daily", indexes = {
        @Index(name = "idx_ga_channel_date", columnList = "stat_date"),
        @Index(name = "idx_ga_channel_keys", columnList = "source,medium,campaign")
})
public class GaChannelDaily {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Integer id;
    @Column(nullable = false) private Date stat_date;
    @Column(length=100) private String source;
    @Column(length=100) private String medium;
    @Column(length=150) private String campaign;
    private Integer users; private Integer sessions; private Integer conversions;
}

