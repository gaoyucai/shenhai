package com.example.admin.modules.analytics.service;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class DashboardService {
    private final JdbcTemplate jdbc;
    public DashboardService(JdbcTemplate jdbc){ this.jdbc = jdbc; }

    public Map<String,Object> getSummary(int days){
        int d = Math.max(1, Math.min(180, days));
        Map<String,Object> resp = new LinkedHashMap<>();

        resp.put("overview", overview(d));
        resp.put("channels", channels(d));
        resp.put("content", content(d));
        resp.put("leads", leads(d));
        return resp;
    }

    private Map<String,Object> overview(int days){
        String union =
                "select created_at, 'contact' as src from contact_submissions where created_at >= now() - interval ? day " +
                "union all " +
                "select created_at, 'quote' as src from quote_requests where created_at >= now() - interval ? day";
        Map<String,Object> m = new LinkedHashMap<>();

        Map<String,Object> totals = jdbc.queryForObject(
                "select sum(case when src='contact' then 1 else 0 end) as contacts, " +
                        "sum(case when src='quote' then 1 else 0 end) as quotes " +
                        "from (" + union + ") x",
                (rs, rn) -> {
                    Map<String,Object> r = new LinkedHashMap<>();
                    r.put("contacts", rs.getInt("contacts"));
                    r.put("quotes", rs.getInt("quotes"));
                    r.put("total", rs.getInt("contacts") + rs.getInt("quotes"));
                    return r;
                }, days, days);
        m.putAll(totals);

        List<Map<String,Object>> series = jdbc.query(
                "select date(created_at) as d, " +
                        "sum(case when src='contact' then 1 else 0 end) as contacts, " +
                        "sum(case when src='quote' then 1 else 0 end) as quotes " +
                        "from (" + union + ") x group by date(created_at) order by d",
                new Object[]{days, days},
                (rs, rn) -> {
                    Map<String,Object> r = new LinkedHashMap<>();
                    r.put("date", rs.getDate("d").toString());
                    int c = rs.getInt("contacts");
                    int q = rs.getInt("quotes");
                    r.put("contacts", c); r.put("quotes", q); r.put("total", c+q);
                    return r;
                }
        );
        m.put("series", series);
        return m;
    }

    private Map<String,Object> channels(int days){
        String sql = "select coalesce(nullif(utm_source,''),'(direct)') as source, " +
                "coalesce(nullif(utm_medium,''),'(none)') as medium, " +
                "coalesce(nullif(utm_campaign,''),'(none)') as campaign, count(1) as cnt " +
                "from ( " +
                "  select utm_source, utm_medium, utm_campaign, created_at from contact_submissions where created_at >= now() - interval ? day " +
                "  union all " +
                "  select utm_source, utm_medium, utm_campaign, created_at from quote_requests where created_at >= now() - interval ? day " +
                ") t group by source, medium, campaign order by cnt desc limit 10";
        List<Map<String,Object>> list = jdbc.query(sql, new Object[]{days, days}, (rs, rn) -> {
            Map<String,Object> r = new LinkedHashMap<>();
            r.put("source", rs.getString("source"));
            r.put("medium", rs.getString("medium"));
            r.put("campaign", rs.getString("campaign"));
            r.put("count", rs.getInt("cnt"));
            return r;
        });
        Map<String,Object> m = new LinkedHashMap<>();
        m.put("top", list);
        return m;
    }

    private Map<String,Object> content(int days){
        String topLanding = "select landing_page as page, count(1) as cnt from (" +
                "  select landing_page, created_at from contact_submissions where created_at >= now() - interval ? day and landing_page is not null and landing_page<>'' " +
                "  union all " +
                "  select landing_page, created_at from quote_requests where created_at >= now() - interval ? day and landing_page is not null and landing_page<>'' " +
                ") t group by page order by cnt desc limit 10";
        List<Map<String,Object>> landing = jdbc.query(topLanding, new Object[]{days, days}, (rs, rn) -> {
            Map<String,Object> r = new LinkedHashMap<>();
            r.put("page", rs.getString("page"));
            r.put("count", rs.getInt("cnt"));
            return r;
        });

        String topRef = "select referrer as ref, count(1) as cnt from (" +
                "  select referrer, created_at from contact_submissions where created_at >= now() - interval ? day and referrer is not null and referrer<>'' " +
                "  union all " +
                "  select referrer, created_at from quote_requests where created_at >= now() - interval ? day and referrer is not null and referrer<>'' " +
                ") t group by ref order by cnt desc limit 10";
        List<Map<String,Object>> refs = jdbc.query(topRef, new Object[]{days, days}, (rs, rn) -> {
            Map<String,Object> r = new LinkedHashMap<>();
            r.put("referrer", rs.getString("ref"));
            r.put("count", rs.getInt("cnt"));
            return r;
        });
        Map<String,Object> m = new LinkedHashMap<>();
        m.put("landing_pages", landing);
        m.put("referrers", refs);
        return m;
    }

    private Map<String,Object> leads(int days){
        String csql = "select status, count(1) as cnt from contact_submissions where created_at >= now() - interval ? day group by status";
        String qsql = "select status, count(1) as cnt from quote_requests where created_at >= now() - interval ? day group by status";
        Map<String,Integer> contact = new LinkedHashMap<>();
        jdbc.query(csql, new Object[]{days}, (rs, rn) -> new java.util.AbstractMap.SimpleEntry<>(rs.getString("status"), rs.getInt("cnt")))
                .forEach(e -> contact.put(e.getKey(), e.getValue()));
        Map<String,Integer> quote = new LinkedHashMap<>();
        jdbc.query(qsql, new Object[]{days}, (rs, rn) -> new java.util.AbstractMap.SimpleEntry<>(rs.getString("status"), rs.getInt("cnt")))
                .forEach(e -> quote.put(e.getKey(), e.getValue()));
        Map<String,Object> m = new LinkedHashMap<>();
        m.put("contacts", contact);
        m.put("quotes", quote);
        return m;
    }
}
