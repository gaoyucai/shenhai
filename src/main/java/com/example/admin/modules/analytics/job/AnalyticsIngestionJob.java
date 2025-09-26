package com.example.admin.modules.analytics.job;

import com.example.admin.modules.analytics.config.AnalyticsProperties;
import com.example.admin.modules.analytics.repo.*;
import com.example.admin.modules.analytics.entity.*;
import com.example.admin.modules.analytics.service.Ga4Service;
import com.example.admin.modules.analytics.service.GscService;
import org.springframework.stereotype.Component;

import java.sql.Date;
import java.time.LocalDate;
import java.util.*;

@Component
public class AnalyticsIngestionJob {
    private final AnalyticsProperties props;
    private final GaDailySummaryRepository gaDailyRepo;
    private final GaChannelDailyRepository gaChannelRepo;
    private final GaLandingDailyRepository gaLandingRepo;
    private final GscQueryDailyRepository gscQueryRepo;
    private final GscPageDailyRepository gscPageRepo;
    private final Ga4Service ga4;
    private final GscService gsc;
    private final com.example.admin.modules.analytics.repo.AnalyticsIngestionLogRepository logRepo;

    public AnalyticsIngestionJob(AnalyticsProperties props,
                                 GaDailySummaryRepository gaDailyRepo,
                                 GaChannelDailyRepository gaChannelRepo,
                                 GaLandingDailyRepository gaLandingRepo,
                                 GscQueryDailyRepository gscQueryRepo,
                                 GscPageDailyRepository gscPageRepo,
                                 Ga4Service ga4, GscService gsc,
                                 com.example.admin.modules.analytics.repo.AnalyticsIngestionLogRepository logRepo){
        this.props = props; this.gaDailyRepo = gaDailyRepo; this.gaChannelRepo = gaChannelRepo;
        this.gaLandingRepo = gaLandingRepo; this.gscQueryRepo = gscQueryRepo; this.gscPageRepo = gscPageRepo;
        this.ga4 = ga4; this.gsc = gsc; this.logRepo = logRepo;
    }

    // 调度方法（由动态调度器调用）
    public void runDaily() {
        if (!props.getIngestion().isEnabled()) return;
        int days = Math.max(1, props.getIngestion().getDays());
        java.util.Set<String> modules = new java.util.LinkedHashSet<>(java.util.Arrays.asList("overview","channels","content","gsc_queries","gsc_pages"));
        ingestOnceWithUser(days, "scheduler", modules);
    }

    // 可选：提供一个手动触发的公共方法供管理端调用
    public void ingestOnce(int days){ ingestOnceWithUser(days, "manual", new java.util.LinkedHashSet<>(java.util.Arrays.asList("overview","channels","content","gsc_queries","gsc_pages"))); }

    public void ingestOnceWithUser(int days, String user){
        ingestOnceWithUser(days, user, new java.util.LinkedHashSet<>(java.util.Arrays.asList("overview","channels","content","gsc_queries","gsc_pages")));
    }

    public void ingestOnceWithUser(int days, String user, java.util.Set<String> modules){
        if (days <= 0) days = 30;
        ingestWithLog(days, user==null? "manual" : user, modules);
    }

    // 删除两参重载以避免编译期歧义（全部使用三参形式）

    private void ingestWithLog(int days, String triggeredBy, java.util.Set<String> modules){
        com.example.admin.modules.analytics.entity.AnalyticsIngestionLog log = new com.example.admin.modules.analytics.entity.AnalyticsIngestionLog();
        log.setStarted_at(new java.sql.Timestamp(System.currentTimeMillis()));
        log.setDays(days); log.setModules(String.join(",", modules)); log.setStatus("running"); log.setTriggered_by(triggeredBy);
        log = logRepo.save(log);
        int ov=0, ch=0, ct=0, q=0, p=0; String msg=null; String status="success";
        try{
            if (modules.contains("overview")) ov = ingestGaOverview(days);
            if (modules.contains("channels")) ch = ingestGaChannels(days);
            if (modules.contains("content")) ct = ingestGaContent(days);
            if (modules.contains("gsc_queries")) q = ingestGscQueries(days);
            if (modules.contains("gsc_pages")) p = ingestGscPages(days);
        }catch(Exception e){
            status = (ov+ch+ct+q+p)>0? "partial" : "error";
            msg = e.getMessage();
        } finally {
            log.setFinished_at(new java.sql.Timestamp(System.currentTimeMillis()));
            log.setGa_overview_count(ov); log.setGa_channels_count(ch); log.setGa_content_count(ct);
            log.setGsc_queries_count(q); log.setGsc_pages_count(p);
            log.setStatus(status); log.setMessage(msg);
            logRepo.save(log);
        }
    }

    private int ingestGaOverview(int days){
        String propertyId = props.getGa4().getPropertyId();
        String cred = props.getGa4().getCredentialsJson();
        if (propertyId==null || propertyId.trim().isEmpty() || cred==null || cred.trim().isEmpty()){
            return 0; // 未配置则跳过
        }
        Map<String,Object> data = ga4.fetchOverviewFromApi(propertyId.trim(), cred.trim(), days);
        @SuppressWarnings("unchecked") List<Map<String,Object>> series = (List<Map<String,Object>>) data.getOrDefault("series", Collections.emptyList());
        for (Map<String,Object> row : series){
            Object dateStr = row.get("date");
            if (dateStr==null) continue;
            LocalDate d = LocalDate.parse(String.valueOf(dateStr));
            GaDailySummary s = gaDailyRepo.findOneByDate(Date.valueOf(d)).orElseGet(GaDailySummary::new);
            s.setStat_date(Date.valueOf(d));
            s.setUsers(((Number)row.getOrDefault("totalUsers", 0)).intValue());
            s.setSessions(((Number)row.getOrDefault("sessions", 0)).intValue());
            s.setEngaged_sessions(((Number)row.getOrDefault("engagedSessions", 0)).intValue());
            s.setEngagement_rate(((Number)row.getOrDefault("engagementRate", 0)).doubleValue());
            s.setAvg_session_duration(((Number)row.getOrDefault("averageSessionDuration", 0)).doubleValue());
            s.setBounce_rate(((Number)row.getOrDefault("bounceRate", 0)).doubleValue());
            gaDailyRepo.save(s);
        }
        return series.size();
    }

    private int ingestGaChannels(int days){
        String propertyId = props.getGa4().getPropertyId();
        String cred = props.getGa4().getCredentialsJson();
        if (propertyId==null || propertyId.trim().isEmpty() || cred==null || cred.trim().isEmpty()){
            return 0;
        }
        List<Map<String,Object>> list = ga4.fetchChannelsFromApi(propertyId.trim(), cred.trim(), days);
        for (Map<String,Object> row : list){
            Object dateStr = row.get("date"); if (dateStr==null) continue;
            LocalDate d = LocalDate.parse(String.valueOf(dateStr));
            String source = toStr(row.get("source"));
            String medium = toStr(row.get("medium"));
            String campaign = toStr(row.get("campaign"));
            GaChannelDaily e = gaChannelRepo.findOne(Date.valueOf(d), source, medium, campaign).orElseGet(GaChannelDaily::new);
            e.setStat_date(Date.valueOf(d));
            e.setSource(source); e.setMedium(medium); e.setCampaign(campaign);
            e.setUsers(((Number)row.getOrDefault("users", 0)).intValue());
            e.setSessions(((Number)row.getOrDefault("sessions", 0)).intValue());
            // conversions 可能为 double，保存为 int 近似或留空，这里转为 int
            e.setConversions(((Number)row.getOrDefault("conversions", 0)).intValue());
            gaChannelRepo.save(e);
        }
        return list.size();
    }

    private int ingestGaContent(int days){
        String propertyId = props.getGa4().getPropertyId();
        String cred = props.getGa4().getCredentialsJson();
        if (propertyId==null || propertyId.trim().isEmpty() || cred==null || cred.trim().isEmpty()){
            return 0;
        }
        List<Map<String,Object>> list = ga4.fetchContentFromApi(propertyId.trim(), cred.trim(), days);
        for (Map<String,Object> row : list){
            Object dateStr = row.get("date"); if (dateStr==null) continue;
            LocalDate d = LocalDate.parse(String.valueOf(dateStr));
            String page = toStr(row.get("landingPage"));
            if (page==null || page.isEmpty()) continue;
            GaLandingDaily e = gaLandingRepo.findOne(Date.valueOf(d), page).orElseGet(GaLandingDaily::new);
            e.setStat_date(Date.valueOf(d));
            e.setLanding_page(page);
            e.setUsers(((Number)row.getOrDefault("users", 0)).intValue());
            e.setSessions(((Number)row.getOrDefault("sessions", 0)).intValue());
            e.setConversions(((Number)row.getOrDefault("conversions", 0)).intValue());
            gaLandingRepo.save(e);
        }
        return list.size();
    }

    private String toStr(Object o){ return o==null? null : String.valueOf(o); }

    private int ingestGscQueries(int days){
        String site = props.getGsc().getSiteUrl();
        String cred = props.getGsc().getCredentialsJson();
        if (site==null || site.trim().isEmpty() || cred==null || cred.trim().isEmpty()){
            return 0;
        }
        List<Map<String,Object>> queries = gsc.topQueries(days);
        for (Map<String,Object> row : queries){
            Object dateStr = row.get("date"); if (dateStr==null) continue;
            LocalDate d = LocalDate.parse(String.valueOf(dateStr));
            String q = toStr(row.get("query")); if (q==null) continue;
            GscQueryDaily e = gscQueryRepo.findOne(Date.valueOf(d), q).orElseGet(GscQueryDaily::new);
            e.setStat_date(Date.valueOf(d));
            e.setQuery_text(q);
            e.setClicks(((Number)row.getOrDefault("clicks", 0)).intValue());
            e.setImpressions(((Number)row.getOrDefault("impressions", 0)).intValue());
            e.setCtr(((Number)row.getOrDefault("ctr", 0)).doubleValue());
            e.setPosition(((Number)row.getOrDefault("position", 0)).doubleValue());
            gscQueryRepo.save(e);
        }
        return queries.size();
    }

    private int ingestGscPages(int days){
        String site = props.getGsc().getSiteUrl();
        String cred = props.getGsc().getCredentialsJson();
        if (site==null || site.trim().isEmpty() || cred==null || cred.trim().isEmpty()){
            return 0;
        }
        List<Map<String,Object>> pages = gsc.topPages(days);
        for (Map<String,Object> row : pages){
            Object dateStr = row.get("date"); if (dateStr==null) continue;
            LocalDate d = LocalDate.parse(String.valueOf(dateStr));
            String p = toStr(row.get("page")); if (p==null) continue;
            GscPageDaily e = gscPageRepo.findOne(Date.valueOf(d), p).orElseGet(GscPageDaily::new);
            e.setStat_date(Date.valueOf(d));
            e.setPage_url(p);
            e.setClicks(((Number)row.getOrDefault("clicks", 0)).intValue());
            e.setImpressions(((Number)row.getOrDefault("impressions", 0)).intValue());
            e.setCtr(((Number)row.getOrDefault("ctr", 0)).doubleValue());
            e.setPosition(((Number)row.getOrDefault("position", 0)).doubleValue());
            gscPageRepo.save(e);
        }
        return pages.size();
    }
}
