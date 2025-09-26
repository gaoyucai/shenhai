package com.example.admin.modules.analytics.repo;

import com.example.admin.modules.analytics.entity.GaDailySummary;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.sql.Date;
import java.util.List;
import java.util.Optional;

public interface GaDailySummaryRepository extends JpaRepository<GaDailySummary, Integer> {
    @Query("select s from GaDailySummary s where s.stat_date between :start and :end order by s.stat_date")
    List<GaDailySummary> range(@Param("start") Date start, @Param("end") Date end);

    @Query("select s from GaDailySummary s where s.stat_date = :d")
    Optional<GaDailySummary> findOneByDate(@Param("d") Date date);

    @Query("select max(s.stat_date) from GaDailySummary s")
    Date latest();
}
