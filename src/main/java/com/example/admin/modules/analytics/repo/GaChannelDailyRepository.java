package com.example.admin.modules.analytics.repo;

import com.example.admin.modules.analytics.entity.GaChannelDaily;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.sql.Date;
import java.util.List;
import java.util.Optional;

public interface GaChannelDailyRepository extends JpaRepository<GaChannelDaily, Integer> {
    @Query("select s from GaChannelDaily s where s.stat_date between :start and :end order by s.stat_date")
    List<GaChannelDaily> range(@Param("start") Date start, @Param("end") Date end);

    @Query("select s from GaChannelDaily s where s.stat_date=:d and s.source=:source and s.medium=:medium and s.campaign=:campaign")
    Optional<GaChannelDaily> findOne(@Param("d") Date date,
                                     @Param("source") String source,
                                     @Param("medium") String medium,
                                     @Param("campaign") String campaign);

    @Query("select max(s.stat_date) from GaChannelDaily s")
    Date latest();
}
