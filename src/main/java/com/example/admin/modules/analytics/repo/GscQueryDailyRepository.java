package com.example.admin.modules.analytics.repo;

import com.example.admin.modules.analytics.entity.GscQueryDaily;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.sql.Date;
import java.util.List;
import java.util.Optional;

public interface GscQueryDailyRepository extends JpaRepository<GscQueryDaily, Integer> {
    @Query("select s from GscQueryDaily s where s.stat_date between :start and :end order by s.stat_date")
    List<GscQueryDaily> range(@Param("start") Date start, @Param("end") Date end);

    @Query("select s from GscQueryDaily s where s.stat_date=:d and s.query_text=:q")
    Optional<GscQueryDaily> findOne(@Param("d") Date date, @Param("q") String query_text);

    @Query("select max(s.stat_date) from GscQueryDaily s")
    Date latest();
}
