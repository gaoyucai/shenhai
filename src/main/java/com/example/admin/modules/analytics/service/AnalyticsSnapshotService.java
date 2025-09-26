package com.example.admin.modules.analytics.service;

import com.example.admin.modules.analytics.entity.GaDailySummary;
import com.example.admin.modules.analytics.repo.GaDailySummaryRepository;
import org.springframework.stereotype.Service;

import java.sql.Date;
import java.time.LocalDate;
import java.util.*;

@Service
public class AnalyticsSnapshotService {
    private final GaDailySummaryRepository gaDailyRepo;
    private final com.example.admin.modules.analytics.repo.GaChannelDailyRepository gaChannelRepo;
    private final com.example.admin.modules.analytics.repo.GaLandingDailyRepository gaLandingRepo;
    private final com.example.admin.modules.analytics.repo.GscQueryDailyRepository gscQueryRepo;
    private final com.example.admin.modules.analytics.repo.GscPageDailyRepository gscPageRepo;
    public AnalyticsSnapshotService(GaDailySummaryRepository gaDailyRepo,
                                    com.example.admin.modules.analytics.repo.GaChannelDailyRepository gaChannelRepo,
                                    com.example.admin.modules.analytics.repo.GaLandingDailyRepository gaLandingRepo,
                                    com.example.admin.modules.analytics.repo.GscQueryDailyRepository gscQueryRepo,
                                    com.example.admin.modules.analytics.repo.GscPageDailyRepository gscPageRepo){
        this.gaDailyRepo = gaDailyRepo; this.gaChannelRepo = gaChannelRepo; this.gaLandingRepo = gaLandingRepo;
        this.gscQueryRepo = gscQueryRepo; this.gscPageRepo = gscPageRepo; }

    public Map<String,Object> gaOverview(int days){
        int d = Math.max(1, Math.min(365, days));
        LocalDate end = LocalDate.now();
        LocalDate start = end.minusDays(d-1);
        List<GaDailySummary> list = gaDailyRepo.range(Date.valueOf(start), Date.valueOf(end));

        Map<String,Object> res = new LinkedHashMap<>();
        int users=0, sessions=0, engaged=0; double engagementRate=0, avgDuration=0, bounceRate=0; int n=0;
        List<Map<String,Object>> series = new ArrayList<>();
        for (GaDailySummary s : list){
            Map<String,Object> row = new LinkedHashMap<>();
            row.put("date", s.getStat_date().toString());
            row.put("users", nullSafe(s.getUsers()));
            row.put("sessions", nullSafe(s.getSessions()));
            row.put("engaged_sessions", nullSafe(s.getEngaged_sessions()));
            row.put("engagement_rate", nullSafe(s.getEngagement_rate()));
            row.put("avg_session_duration", nullSafe(s.getAvg_session_duration()));
            row.put("bounce_rate", nullSafe(s.getBounce_rate()));
            series.add(row);

            users += nullSafe(s.getUsers());
            sessions += nullSafe(s.getSessions());
            engaged += nullSafe(s.getEngaged_sessions());
            engagementRate += nullSafe(s.getEngagement_rate());
            avgDuration += nullSafe(s.getAvg_session_duration());
            bounceRate += nullSafe(s.getBounce_rate());
            n++;
        }
        res.put("users", users);
        res.put("sessions", sessions);
        res.put("engaged_sessions", engaged);
        res.put("engagement_rate", n>0? engagementRate/n : 0);
        res.put("avg_session_duration", n>0? avgDuration/n : 0);
        res.put("bounce_rate", n>0? bounceRate/n : 0);
        res.put("series", series);
        return res;
    }

    private int nullSafe(Integer v){ return v==null? 0 : v; }
    private double nullSafe(Double v){ return v==null? 0.0 : v; }

    public List<Map<String,Object>> gaChannelsTop(int days){
        int d = Math.max(1, Math.min(365, days));
        LocalDate end = LocalDate.now();
        LocalDate start = end.minusDays(d-1);
        List<com.example.admin.modules.analytics.entity.GaChannelDaily> list =
                gaChannelRepo.range(Date.valueOf(start), Date.valueOf(end));
        Map<String,Map<String,Object>> acc = new LinkedHashMap<>();
        for (com.example.admin.modules.analytics.entity.GaChannelDaily e : list){
            String key = (e.getSource()==null?"":e.getSource())+"|"+(e.getMedium()==null?"":e.getMedium())+"|"+(e.getCampaign()==null?"":e.getCampaign());
            Map<String,Object> m = acc.computeIfAbsent(key, k->{
                Map<String,Object> x = new LinkedHashMap<>();
                x.put("source", e.getSource()); x.put("medium", e.getMedium()); x.put("campaign", e.getCampaign());
                x.put("users", 0); x.put("sessions", 0); x.put("conversions", 0);
                return x;
            });
            m.put("users", ((Integer)m.get("users")) + (e.getUsers()==null?0:e.getUsers()));
            m.put("sessions", ((Integer)m.get("sessions")) + (e.getSessions()==null?0:e.getSessions()));
            m.put("conversions", ((Integer)m.get("conversions")) + (e.getConversions()==null?0:e.getConversions()));
        }
        List<Map<String,Object>> out = new ArrayList<>(acc.values());
        out.sort((a,b)-> Integer.compare((Integer)b.get("sessions"), (Integer)a.get("sessions")));
        if (out.size()>10) out = out.subList(0, 10);
        return out;
    }

    public List<Map<String,Object>> gaContentTop(int days){
        int d = Math.max(1, Math.min(365, days));
        LocalDate end = LocalDate.now();
        LocalDate start = end.minusDays(d-1);
        List<com.example.admin.modules.analytics.entity.GaLandingDaily> list =
                gaLandingRepo.range(Date.valueOf(start), Date.valueOf(end));
        Map<String,Map<String,Object>> acc = new LinkedHashMap<>();
        for (com.example.admin.modules.analytics.entity.GaLandingDaily e : list){
            String key = e.getLanding_page(); if (key==null) continue;
            Map<String,Object> m = acc.computeIfAbsent(key, k->{
                Map<String,Object> x = new LinkedHashMap<>();
                x.put("page", k);
                x.put("users", 0); x.put("sessions", 0); x.put("conversions", 0);
                return x;
            });
            m.put("users", ((Integer)m.get("users")) + (e.getUsers()==null?0:e.getUsers()));
            m.put("sessions", ((Integer)m.get("sessions")) + (e.getSessions()==null?0:e.getSessions()));
            m.put("conversions", ((Integer)m.get("conversions")) + (e.getConversions()==null?0:e.getConversions()));
        }
        List<Map<String,Object>> out = new ArrayList<>(acc.values());
        out.sort((a,b)-> Integer.compare((Integer)b.get("sessions"), (Integer)a.get("sessions")));
        if (out.size()>10) out = out.subList(0, 10);
        return out;
    }

    public List<Map<String,Object>> gscQueriesTop(int days){
        int d = Math.max(1, Math.min(365, days));
        LocalDate end = LocalDate.now();
        LocalDate start = end.minusDays(d-1);
        List<com.example.admin.modules.analytics.entity.GscQueryDaily> list =
                gscQueryRepo.range(Date.valueOf(start), Date.valueOf(end));
        Map<String, Agg> acc = new LinkedHashMap<>();
        for (com.example.admin.modules.analytics.entity.GscQueryDaily e : list){
            String key = e.getQuery_text(); if (key==null) continue;
            Agg a = acc.computeIfAbsent(key, k-> new Agg());
            a.clicks += nz(e.getClicks());
            a.impr += nz(e.getImpressions());
            a.ctrW += nzD(e.getCtr()) * nz(e.getImpressions()); // weighted by impressions
            a.posW += nzD(e.getPosition()) * nz(e.getImpressions());
        }
        List<Map<String,Object>> out = new ArrayList<>();
        for (Map.Entry<String,Agg> en : acc.entrySet()){
            Agg a = en.getValue();
            Map<String,Object> m = new LinkedHashMap<>();
            m.put("query", en.getKey());
            m.put("clicks", a.clicks);
            m.put("impressions", a.impr);
            m.put("ctr", a.impr>0? a.ctrW / a.impr : 0.0);
            m.put("position", a.impr>0? a.posW / a.impr : 0.0);
            out.add(m);
        }
        out.sort((a,b)-> Integer.compare((Integer)b.get("clicks"), (Integer)a.get("clicks")));
        if (out.size()>10) out = out.subList(0, 10);
        return out;
    }

    public List<Map<String,Object>> gscPagesTop(int days){
        int d = Math.max(1, Math.min(365, days));
        LocalDate end = LocalDate.now();
        LocalDate start = end.minusDays(d-1);
        List<com.example.admin.modules.analytics.entity.GscPageDaily> list =
                gscPageRepo.range(Date.valueOf(start), Date.valueOf(end));
        Map<String, Agg> acc = new LinkedHashMap<>();
        for (com.example.admin.modules.analytics.entity.GscPageDaily e : list){
            String key = e.getPage_url(); if (key==null) continue;
            Agg a = acc.computeIfAbsent(key, k-> new Agg());
            a.clicks += nz(e.getClicks());
            a.impr += nz(e.getImpressions());
            a.ctrW += nzD(e.getCtr()) * nz(e.getImpressions());
            a.posW += nzD(e.getPosition()) * nz(e.getImpressions());
        }
        List<Map<String,Object>> out = new ArrayList<>();
        for (Map.Entry<String,Agg> en : acc.entrySet()){
            Agg a = en.getValue();
            Map<String,Object> m = new LinkedHashMap<>();
            m.put("page", en.getKey());
            m.put("clicks", a.clicks);
            m.put("impressions", a.impr);
            m.put("ctr", a.impr>0? a.ctrW / a.impr : 0.0);
            m.put("position", a.impr>0? a.posW / a.impr : 0.0);
            out.add(m);
        }
        out.sort((a,b)-> Integer.compare((Integer)b.get("clicks"), (Integer)a.get("clicks")));
        if (out.size()>10) out = out.subList(0, 10);
        return out;
    }

    private static class Agg { int clicks=0; int impr=0; double ctrW=0; double posW=0; }
    private int nz(Integer v){ return v==null? 0 : v; }
    private double nzD(Double v){ return v==null? 0.0 : v; }

    public Map<String,Object> latestSnapshotDates(){
        Map<String,Object> m = new LinkedHashMap<>();
        m.put("ga_overview", gaDailyRepo.latest());
        m.put("ga_channels", gaChannelRepo.latest());
        m.put("ga_content", gaLandingRepo.latest());
        m.put("gsc_queries", gscQueryRepo.latest());
        m.put("gsc_pages", gscPageRepo.latest());
        return m;
    }
}
