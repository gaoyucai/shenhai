package com.example.admin.modules.analytics.repo;

import com.example.admin.modules.analytics.entity.GaLandingDaily;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.sql.Date;
import java.util.List;
import java.util.Optional;

public interface GaLandingDailyRepository extends JpaRepository<GaLandingDaily, Integer> {
    @Query("select s from GaLandingDaily s where s.stat_date between :start and :end order by s.stat_date")
    List<GaLandingDaily> range(@Param("start") Date start, @Param("end") Date end);

    @Query("select s from GaLandingDaily s where s.stat_date=:d and s.landing_page=:page")
    Optional<GaLandingDaily> findOne(@Param("d") Date date, @Param("page") String page);

    @Query("select max(s.stat_date) from GaLandingDaily s")
    Date latest();
}
