package com.example.admin.modules.analytics.service;

import com.example.admin.modules.analytics.config.AnalyticsProperties;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import com.google.auth.oauth2.GoogleCredentials;
import com.google.auth.oauth2.ServiceAccountCredentials;

import java.io.ByteArrayInputStream;
import java.io.FileInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.*;

@Service
public class GscService {
    private static final String SCOPE_GSC_READONLY = "https://www.googleapis.com/auth/webmasters.readonly";
    private final AnalyticsProperties props;
    private final RestTemplate http = new RestTemplate();
    public GscService(AnalyticsProperties props){ this.props = props; }

    @Cacheable(value = "gsc", key = "'queries:' + #days")
    public List<Map<String,Object>> topQueries(int days){
        String site = props.getGsc().getSiteUrl();
        String cred = props.getGsc().getCredentialsJson();
        if (site==null || site.trim().isEmpty() || cred==null || cred.trim().isEmpty()){
            return Collections.emptyList();
        }
        return fetchFromApi(site.trim(), cred.trim(), days, true);
    }

    @Cacheable(value = "gsc", key = "'pages:' + #days")
    public List<Map<String,Object>> topPages(int days){
        String site = props.getGsc().getSiteUrl();
        String cred = props.getGsc().getCredentialsJson();
        if (site==null || site.trim().isEmpty() || cred==null || cred.trim().isEmpty()){
            return Collections.emptyList();
        }
        return fetchFromApi(site.trim(), cred.trim(), days, false);
    }

    public List<Map<String,Object>> fetchFromApi(String siteUrl, String credentialsJsonOrPath, int days, boolean queryMode){
        String token = getAccessToken(credentialsJsonOrPath);
        if (token==null) return Collections.emptyList();
        LocalDate end = LocalDate.now();
        LocalDate start = end.minusDays(Math.max(1, days)-1);

        Map<String,Object> body = new LinkedHashMap<>();
        body.put("startDate", start.toString());
        body.put("endDate", end.toString());
        body.put("dimensions", Arrays.asList("date", queryMode? "query" : "page"));
        body.put("rowLimit", 25000);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(token);
        HttpEntity<Map<String,Object>> req = new HttpEntity<>(body, headers);
        String url = "https://searchconsole.googleapis.com/webmasters/v3/sites/"+encodeSite(siteUrl)+"/searchAnalytics/query";
        ResponseEntity<Map> resp = http.postForEntity(url, req, Map.class);
        if (!resp.getStatusCode().is2xxSuccessful() || resp.getBody()==null) return Collections.emptyList();

        Object rowsObj = resp.getBody().get("rows");
        if (!(rowsObj instanceof List)) return Collections.emptyList();
        @SuppressWarnings("unchecked") List<Map<String,Object>> rows = (List<Map<String,Object>>) rowsObj;
        List<Map<String,Object>> out = new ArrayList<>();
        for (Map<String,Object> row : rows){
            Map<String,Object> item = new LinkedHashMap<>();
            List<String> keys = (List<String>) row.get("keys");
            if (keys==null || keys.size()<2) continue;
            item.put("date", keys.get(0));
            item.put(queryMode? "query" : "page", keys.get(1));
            item.put("clicks", toNum(row.get("clicks")));
            item.put("impressions", toNum(row.get("impressions")));
            item.put("ctr", toDouble(row.get("ctr")));
            item.put("position", toDouble(row.get("position")));
            out.add(item);
        }
        return out;
    }

    private String getAccessToken(String credentialsJsonOrPath){
        try {
            InputStream in;
            String c = credentialsJsonOrPath.trim();
            if (c.startsWith("{") && c.endsWith("}")){
                in = new ByteArrayInputStream(c.getBytes(StandardCharsets.UTF_8));
            } else {
                in = new FileInputStream(c);
            }
            GoogleCredentials cred = ServiceAccountCredentials.fromStream(in)
                    .createScoped(Collections.singletonList(SCOPE_GSC_READONLY));
            cred.refreshIfExpired();
            return cred.refreshAccessToken().getTokenValue();
        } catch(Exception e){
            return null;
        }
    }

    private String encodeSite(String site){
        // 简单处理：空格替换与保留 URL 中的特殊字符
        return site.replace(" ", "%20");
    }
    private int toNum(Object o){
        if (o instanceof Number) return ((Number)o).intValue();
        try { return (int) Double.parseDouble(String.valueOf(o)); } catch(Exception e){ return 0; }
    }
    private double toDouble(Object o){
        if (o instanceof Number) return ((Number)o).doubleValue();
        try { return Double.parseDouble(String.valueOf(o)); } catch(Exception e){ return 0; }
    }
}
