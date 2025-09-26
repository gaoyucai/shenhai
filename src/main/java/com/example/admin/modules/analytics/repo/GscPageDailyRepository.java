package com.example.admin.modules.analytics.repo;

import com.example.admin.modules.analytics.entity.GscPageDaily;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.sql.Date;
import java.util.List;
import java.util.Optional;

public interface GscPageDailyRepository extends JpaRepository<GscPageDaily, Integer> {
    @Query("select s from GscPageDaily s where s.stat_date between :start and :end order by s.stat_date")
    List<GscPageDaily> range(@Param("start") Date start, @Param("end") Date end);

    @Query("select s from GscPageDaily s where s.stat_date=:d and s.page_url=:p")
    Optional<GscPageDaily> findOne(@Param("d") Date date, @Param("p") String page_url);

    @Query("select max(s.stat_date) from GscPageDaily s")
    Date latest();
}
