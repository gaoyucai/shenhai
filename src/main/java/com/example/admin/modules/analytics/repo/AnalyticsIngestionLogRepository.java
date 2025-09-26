package com.example.admin.modules.analytics.repo;

import com.example.admin.modules.analytics.entity.AnalyticsIngestionLog;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface AnalyticsIngestionLogRepository extends JpaRepository<AnalyticsIngestionLog, Integer> {
    @Query("select l from AnalyticsIngestionLog l order by l.started_at desc")
    List<AnalyticsIngestionLog> recent(Pageable pageable);
}

