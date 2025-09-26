package com.example.admin.modules.analytics.controller;

import com.example.admin.common.api.ApiResponse;
import com.example.admin.modules.analytics.service.Ga4Service;
import com.example.admin.modules.analytics.service.GscService;
import com.example.admin.modules.analytics.service.AnalyticsSnapshotService;
import com.example.admin.modules.analytics.job.AnalyticsIngestionJob;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/analytics")
@PreAuthorize("hasAnyAuthority('admin','super_admin')")
public class AnalyticsController {
    private final Ga4Service ga4;
    private final GscService gsc;
    private final AnalyticsSnapshotService snapshots;
    private final AnalyticsIngestionJob ingestionJob;
    private final com.example.admin.modules.analytics.repo.AnalyticsIngestionLogRepository logRepo;
    private final com.example.admin.modules.analytics.config.AnalyticsProperties analyticsProps;
    private final com.example.admin.modules.analytics.config.AnalyticsCronHolder cronHolder;
    public AnalyticsController(Ga4Service ga4, GscService gsc, AnalyticsSnapshotService snapshots,
                               AnalyticsIngestionJob ingestionJob,
                               com.example.admin.modules.analytics.repo.AnalyticsIngestionLogRepository logRepo,
                               com.example.admin.modules.analytics.config.AnalyticsProperties analyticsProps,
                               com.example.admin.modules.analytics.config.AnalyticsCronHolder cronHolder){
        this.ga4 = ga4; this.gsc = gsc; this.snapshots = snapshots; this.ingestionJob = ingestionJob; this.logRepo = logRepo; this.analyticsProps = analyticsProps; this.cronHolder = cronHolder; }

    // GA4
    @GetMapping("/ga4/overview")
    public ApiResponse<?> ga4Overview(@RequestParam(defaultValue = "28") int days){
        return ApiResponse.ok(ga4.overview(days));
    }
    @GetMapping("/ga4/channels")
    public ApiResponse<?> ga4Channels(@RequestParam(defaultValue = "28") int days){
        return ApiResponse.ok(ga4.channels(days));
    }
    @GetMapping("/ga4/content")
    public ApiResponse<?> ga4Content(@RequestParam(defaultValue = "28") int days){
        return ApiResponse.ok(ga4.content(days));
    }

    // GA4 Snapshot Overview (from DB)
    @GetMapping("/ga4/snapshot/overview")
    public ApiResponse<?> ga4SnapshotOverview(@RequestParam(defaultValue = "28") int days){
        return ApiResponse.ok(snapshots.gaOverview(days));
    }

    // GA4 Snapshot Channels Top (from DB)
    @GetMapping("/ga4/snapshot/channels")
    public ApiResponse<?> ga4SnapshotChannels(@RequestParam(defaultValue = "28") int days){
        return ApiResponse.ok(snapshots.gaChannelsTop(days));
    }

    // GA4 Snapshot Content Top (from DB)
    @GetMapping("/ga4/snapshot/content")
    public ApiResponse<?> ga4SnapshotContent(@RequestParam(defaultValue = "28") int days){
        return ApiResponse.ok(snapshots.gaContentTop(days));
    }

    // Admin: 手动触发数据回填（近 days 天）
    @PostMapping("/ingest")
    public ApiResponse<?> ingest(@RequestParam(defaultValue = "28") int days,
                                 @RequestParam(name = "modules", required = false) String modulesCsv){
        String user = null;
        try { user = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication().getName(); } catch(Exception ignore) {}
        java.util.Set<String> modules = new java.util.LinkedHashSet<>();
        if (modulesCsv==null || modulesCsv.trim().isEmpty()) {
            modules.addAll(java.util.Arrays.asList("overview","channels","content","gsc_queries","gsc_pages"));
        } else {
            for (String m : modulesCsv.split(",")) { String t = m.trim(); if (!t.isEmpty()) modules.add(t); }
            if (modules.isEmpty()) modules.addAll(java.util.Arrays.asList("overview","channels","content","gsc_queries","gsc_pages"));
        }
        ingestionJob.ingestOnceWithUser(days, user, modules);
        return ApiResponse.ok("ingestion triggered");
    }

    // 查询各快照表的最新统计日期
    @GetMapping("/snapshot/latest")
    public ApiResponse<?> latest(){
        return ApiResponse.ok(snapshots.latestSnapshotDates());
    }

    // 最近 N 次刷新日志
    @GetMapping("/ingest/logs")
    public ApiResponse<?> logs(@RequestParam(defaultValue = "20") int limit){
        int lim = Math.max(1, Math.min(100, limit));
        org.springframework.data.domain.Pageable p = org.springframework.data.domain.PageRequest.of(0, lim);
        return ApiResponse.ok(logRepo.recent(p));
    }

    // 配置查看：调度开关与 cron
    @GetMapping("/config")
    public ApiResponse<?> config(){
        java.util.Map<String,Object> m = new java.util.LinkedHashMap<>();
        com.example.admin.modules.analytics.config.AnalyticsProperties.Ingestion ing = analyticsProps.getIngestion();
        m.put("ingestionEnabled", ing.isEnabled());
        m.put("ingestionDays", Math.max(1, ing.getDays()));
        m.put("cron", cronHolder.getCron());
        return ApiResponse.ok(m);
    }

    public static class UpdateConfigReq {
        public Boolean ingestionEnabled;
        public Integer ingestionDays;
        public String cron;
    }

    // 更新配置（启停、天数、Cron）。Cron 运行时即时生效；启停与天数在下一次调度生效。
    @PostMapping("/config")
    public ApiResponse<?> updateConfig(@RequestBody UpdateConfigReq req){
        com.example.admin.modules.analytics.config.AnalyticsProperties.Ingestion ing = analyticsProps.getIngestion();
        if (req.ingestionEnabled != null) ing.setEnabled(req.ingestionEnabled);
        if (req.ingestionDays != null && req.ingestionDays > 0) ing.setDays(req.ingestionDays);
        if (req.cron != null && !req.cron.trim().isEmpty()) { ing.setCron(req.cron.trim()); cronHolder.setCron(req.cron.trim()); }
        java.util.Map<String,Object> m = new java.util.LinkedHashMap<>();
        m.put("ingestionEnabled", ing.isEnabled());
        m.put("ingestionDays", Math.max(1, ing.getDays()));
        m.put("cron", cronHolder.getCron());
        return ApiResponse.ok(m);
    }

    // 下次执行时间（若已关闭调度则返回 null）
    @GetMapping("/next-run")
    public ApiResponse<?> nextRun(){
        java.util.Map<String,Object> m = new java.util.LinkedHashMap<>();
        try{
            if (!analyticsProps.getIngestion().isEnabled()) { m.put("nextRun", null); return ApiResponse.ok(m); }
            org.springframework.scheduling.support.CronTrigger ct = new org.springframework.scheduling.support.CronTrigger(cronHolder.getCron());
            java.util.Date next = ct.nextExecutionTime(new org.springframework.scheduling.TriggerContext(){
                public java.util.Date lastScheduledExecutionTime(){ return null; }
                public java.util.Date lastActualExecutionTime(){ return null; }
                public java.util.Date lastCompletionTime(){ return new java.util.Date(); }
            });
            m.put("nextRun", next==null? null : new java.sql.Timestamp(next.getTime()));
        }catch(Exception e){ m.put("nextRun", null); m.put("error", e.getMessage()); }
        return ApiResponse.ok(m);
    }

    // 未来 N 次执行时间预览
    @GetMapping("/next-runs")
    public ApiResponse<?> nextRuns(@RequestParam(defaultValue = "5") int count){
        java.util.Map<String,Object> m = new java.util.LinkedHashMap<>();
        java.util.List<java.sql.Timestamp> list = new java.util.ArrayList<>();
        try{
            if (count<=0) count = 1; if (count>20) count = 20;
            if (analyticsProps.getIngestion().isEnabled()){
                org.springframework.scheduling.support.CronTrigger ct = new org.springframework.scheduling.support.CronTrigger(cronHolder.getCron());
                org.springframework.scheduling.TriggerContext ctx = new org.springframework.scheduling.TriggerContext(){
                    java.util.Date last = new java.util.Date();
                    public java.util.Date lastScheduledExecutionTime(){ return null; }
                    public java.util.Date lastActualExecutionTime(){ return null; }
                    public java.util.Date lastCompletionTime(){ return last; }
                };
                java.util.Date base = new java.util.Date();
                for (int i=0;i<count;i++){
                    final java.util.Date iterationBase = base;
                    java.util.Date next = ct.nextExecutionTime(new org.springframework.scheduling.TriggerContext(){
                        public java.util.Date lastScheduledExecutionTime(){ return null; }
                        public java.util.Date lastActualExecutionTime(){ return null; }
                        public java.util.Date lastCompletionTime(){ return iterationBase; }
                    });
                    if (next==null) break;
                    list.add(new java.sql.Timestamp(next.getTime()));
                    base = new java.util.Date(next.getTime()+1000);
                }
            }
        }catch(Exception e){ m.put("error", e.getMessage()); }
        m.put("nextRuns", list);
        return ApiResponse.ok(m);
    }

    // 连接测试（GA4/GSC）
    @GetMapping("/test")
    public ApiResponse<?> test(@RequestParam(defaultValue = "both") String type,
                               @RequestParam(defaultValue = "1") int days){
        Map<String,Object> r = new java.util.LinkedHashMap<>();
        try{
            if ("ga4".equalsIgnoreCase(type) || "both".equalsIgnoreCase(type)){
                String pid = analyticsProps.getGa4().getPropertyId();
                String cred = analyticsProps.getGa4().getCredentialsJson();
                Map<String,Object> m = ga4.fetchOverviewFromApi(String.valueOf(pid), String.valueOf(cred), Math.max(1, days));
                r.put("ga4", m!=null && m.get("series")!=null);
            }
        } catch(Exception e){ r.put("ga4", false); r.put("ga4_error", e.getMessage()); }
        try{
            if ("gsc".equalsIgnoreCase(type) || "both".equalsIgnoreCase(type)){
                java.util.List<java.util.Map<String,Object>> m = gsc.fetchFromApi(analyticsProps.getGsc().getSiteUrl(), analyticsProps.getGsc().getCredentialsJson(), Math.max(1, days), true);
                r.put("gsc", m!=null);
            }
        } catch(Exception e){ r.put("gsc", false); r.put("gsc_error", e.getMessage()); }
        return ApiResponse.ok(r);
    }

    // GSC
    @GetMapping("/gsc/queries")
    public ApiResponse<?> gscQueries(@RequestParam(defaultValue = "28") int days){
        return ApiResponse.ok(gsc.topQueries(days));
    }
    @GetMapping("/gsc/pages")
    public ApiResponse<?> gscPages(@RequestParam(defaultValue = "28") int days){
        return ApiResponse.ok(gsc.topPages(days));
    }

    // GSC Snapshots
    @GetMapping("/gsc/snapshot/queries")
    public ApiResponse<?> gscSnapshotQueries(@RequestParam(defaultValue = "28") int days){
        return ApiResponse.ok(snapshots.gscQueriesTop(days));
    }
    @GetMapping("/gsc/snapshot/pages")
    public ApiResponse<?> gscSnapshotPages(@RequestParam(defaultValue = "28") int days){
        return ApiResponse.ok(snapshots.gscPagesTop(days));
    }
}
