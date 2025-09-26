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
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class Ga4Service {
    private static final String SCOPE_ANALYTICS_READONLY = "https://www.googleapis.com/auth/analytics.readonly";
    private final AnalyticsProperties props;
    private final RestTemplate http = new RestTemplate();
    public Ga4Service(AnalyticsProperties props){ this.props = props; }

    // 概览：用户、会话、参与度等（缓存 API 结果，后续由作业写快照）
    @Cacheable(value = "ga4", key = "'overview:' + #days")
    public Map<String,Object> overview(int days){
        String propertyId = props.getGa4().getPropertyId();
        String cred = props.getGa4().getCredentialsJson();
        if (propertyId==null || propertyId.trim().isEmpty() || cred==null || cred.trim().isEmpty()){
            Map<String,Object> r = new LinkedHashMap<>();
            r.put("propertyId", propertyId);
            r.put("days", days);
            r.put("series", Collections.emptyList());
            return r; // 未配置则返回空
        }
        return fetchOverviewFromApi(propertyId.trim(), cred.trim(), days);
    }

    @Cacheable(value = "ga4", key = "'channels:' + #days")
    public List<Map<String,Object>> channels(int days){
        String propertyId = props.getGa4().getPropertyId();
        String cred = props.getGa4().getCredentialsJson();
        if (propertyId==null || propertyId.trim().isEmpty() || cred==null || cred.trim().isEmpty()){
            return Collections.emptyList();
        }
        return fetchChannelsFromApi(propertyId.trim(), cred.trim(), days);
    }

    @Cacheable(value = "ga4", key = "'content:' + #days")
    public List<Map<String,Object>> content(int days){
        String propertyId = props.getGa4().getPropertyId();
        String cred = props.getGa4().getCredentialsJson();
        if (propertyId==null || propertyId.trim().isEmpty() || cred==null || cred.trim().isEmpty()){
            return Collections.emptyList();
        }
        return fetchContentFromApi(propertyId.trim(), cred.trim(), days);
    }

    public Map<String,Object> fetchOverviewFromApi(String propertyId, String credentialsJsonOrPath, int days){
        String token = getAccessToken(credentialsJsonOrPath);
        if (token==null) return Collections.emptyMap();

        LocalDate end = LocalDate.now();
        LocalDate start = end.minusDays(Math.max(1, days)-1);
        // GA4 API 需要 yyyy-MM-dd 日期
        Map<String,Object> body = new LinkedHashMap<>();
        List<Map<String,String>> dimensions = new ArrayList<>(); dimensions.add(Collections.singletonMap("name","date"));
        List<Map<String,String>> metrics = new ArrayList<>();
        for (String m : new String[]{"totalUsers","sessions","engagedSessions","engagementRate","averageSessionDuration","bounceRate"}){
            Map<String,String> mm = new LinkedHashMap<>(); mm.put("name", m); metrics.add(mm);
        }
        List<Map<String,String>> ranges = new ArrayList<>();
        Map<String,String> range = new LinkedHashMap<>();
        range.put("startDate", start.format(DateTimeFormatter.ISO_DATE));
        range.put("endDate", end.format(DateTimeFormatter.ISO_DATE));
        ranges.add(range);
        body.put("dateRanges", ranges);
        body.put("dimensions", dimensions);
        body.put("metrics", metrics);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(token);
        HttpEntity<Map<String,Object>> req = new HttpEntity<>(body, headers);
        String url = "https://analyticsdata.googleapis.com/v1beta/properties/"+propertyId+":runReport";
        ResponseEntity<Map> resp = http.postForEntity(url, req, Map.class);

        Map<String,Object> result = new LinkedHashMap<>();
        List<Map<String,Object>> series = new ArrayList<>();
        result.put("series", series);
        if (!resp.getStatusCode().is2xxSuccessful() || resp.getBody()==null) return result;

        Object rowsObj = resp.getBody().get("rows");
        if (!(rowsObj instanceof List)) return result;
        @SuppressWarnings("unchecked") List<Map<String,Object>> rows = (List<Map<String,Object>>) rowsObj;
        for (Map<String,Object> row : rows){
            Map<String,Object> item = new LinkedHashMap<>();
            // date is dimensionValues[0].value, format yyyyMMdd
            List<Map<String,String>> dims = (List<Map<String,String>>) row.get("dimensionValues");
            String d = dims!=null && !dims.isEmpty()? dims.get(0).get("value") : null;
            if (d!=null && d.length()==8){
                String iso = d.substring(0,4)+"-"+d.substring(4,6)+"-"+d.substring(6,8);
                item.put("date", iso);
            } else {
                item.put("date", d);
            }
            List<Map<String,String>> mets = (List<Map<String,String>>) row.get("metricValues");
            double[] vals = new double[6];
            for (int i=0;i<Math.min(6, mets!=null?mets.size():0);i++){
                try { vals[i] = Double.parseDouble(mets.get(i).get("value")); } catch(Exception ignore){ vals[i]=0; }
            }
            item.put("totalUsers", (int)vals[0]);
            item.put("sessions", (int)vals[1]);
            item.put("engagedSessions", (int)vals[2]);
            item.put("engagementRate", vals[3]);
            item.put("averageSessionDuration", vals[4]);
            item.put("bounceRate", vals[5]);
            series.add(item);
        }
        return result;
    }

    public List<Map<String,Object>> fetchChannelsFromApi(String propertyId, String credentialsJsonOrPath, int days){
        String token = getAccessToken(credentialsJsonOrPath);
        if (token==null) return Collections.emptyList();

        LocalDate end = LocalDate.now();
        LocalDate start = end.minusDays(Math.max(1, days)-1);
        Map<String,Object> body = new LinkedHashMap<>();
        List<Map<String,String>> dimensions = new ArrayList<>();
        // date + channel group + source/medium + campaign
        for (String d : new String[]{"date","sessionDefaultChannelGroup","sessionSourceMedium","sessionCampaignName"}){
            Map<String,String> dm = new LinkedHashMap<>(); dm.put("name", d); dimensions.add(dm);
        }
        List<Map<String,String>> metrics = new ArrayList<>();
        for (String m : new String[]{"totalUsers","sessions","conversions"}){
            Map<String,String> mm = new LinkedHashMap<>(); mm.put("name", m); metrics.add(mm);
        }
        List<Map<String,String>> ranges = new ArrayList<>();
        Map<String,String> range = new LinkedHashMap<>();
        range.put("startDate", start.format(DateTimeFormatter.ISO_DATE));
        range.put("endDate", end.format(DateTimeFormatter.ISO_DATE));
        ranges.add(range);
        body.put("dateRanges", ranges);
        body.put("dimensions", dimensions);
        body.put("metrics", metrics);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(token);
        HttpEntity<Map<String,Object>> req = new HttpEntity<>(body, headers);
        String url = "https://analyticsdata.googleapis.com/v1beta/properties/"+propertyId+":runReport";
        ResponseEntity<Map> resp = http.postForEntity(url, req, Map.class);

        if (!resp.getStatusCode().is2xxSuccessful() || resp.getBody()==null) return Collections.emptyList();
        Object rowsObj = resp.getBody().get("rows");
        if (!(rowsObj instanceof List)) return Collections.emptyList();
        @SuppressWarnings("unchecked") List<Map<String,Object>> rows = (List<Map<String,Object>>) rowsObj;

        List<Map<String,Object>> out = new ArrayList<>();
        for (Map<String,Object> row : rows){
            Map<String,Object> item = new LinkedHashMap<>();
            List<Map<String,String>> dims = (List<Map<String,String>>) row.get("dimensionValues");
            String d = valAt(dims, 0);
            if (d!=null && d.length()==8){ d = d.substring(0,4)+"-"+d.substring(4,6)+"-"+d.substring(6,8); }
            item.put("date", d);
            String channel = valAt(dims, 1); item.put("channel", channel);
            String srcMed = valAt(dims, 2);
            String source = null, medium = null;
            if (srcMed!=null){
                int idx = srcMed.indexOf("/");
                if (idx>0){ source = srcMed.substring(0, idx).trim(); medium = srcMed.substring(idx+1).trim(); }
                else { source = srcMed; medium = "(none)"; }
            }
            item.put("source", source);
            item.put("medium", medium);
            item.put("campaign", valAt(dims, 3));
            List<Map<String,String>> mets = (List<Map<String,String>>) row.get("metricValues");
            double users = numAt(mets, 0); double sessions = numAt(mets, 1); double conv = numAt(mets, 2);
            item.put("users", (int)users);
            item.put("sessions", (int)sessions);
            item.put("conversions", conv);
            out.add(item);
        }
        return out;
    }

    private String valAt(List<Map<String,String>> list, int idx){
        if (list==null || list.size()<=idx) return null;
        return list.get(idx).get("value");
    }
    private double numAt(List<Map<String,String>> list, int idx){
        try{
            if (list==null || list.size()<=idx) return 0;
            return Double.parseDouble(list.get(idx).get("value"));
        }catch(Exception e){ return 0; }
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
                    .createScoped(Collections.singletonList(SCOPE_ANALYTICS_READONLY));
            cred.refreshIfExpired();
            return cred.refreshAccessToken().getTokenValue();
        } catch(Exception e){
            return null;
        }
    }

    public List<Map<String,Object>> fetchContentFromApi(String propertyId, String credentialsJsonOrPath, int days){
        String token = getAccessToken(credentialsJsonOrPath);
        if (token==null) return Collections.emptyList();

        LocalDate end = LocalDate.now();
        LocalDate start = end.minusDays(Math.max(1, days)-1);
        Map<String,Object> body = new LinkedHashMap<>();
        List<Map<String,String>> dimensions = new ArrayList<>();
        // date + landingPage（不含查询串，避免过长）
        for (String d : new String[]{"date","landingPage"}){
            Map<String,String> dm = new LinkedHashMap<>(); dm.put("name", d); dimensions.add(dm);
        }
        List<Map<String,String>> metrics = new ArrayList<>();
        for (String m : new String[]{"totalUsers","sessions","conversions"}){
            Map<String,String> mm = new LinkedHashMap<>(); mm.put("name", m); metrics.add(mm);
        }
        List<Map<String,String>> ranges = new ArrayList<>();
        Map<String,String> range = new LinkedHashMap<>();
        range.put("startDate", start.format(DateTimeFormatter.ISO_DATE));
        range.put("endDate", end.format(DateTimeFormatter.ISO_DATE));
        ranges.add(range);
        body.put("dateRanges", ranges);
        body.put("dimensions", dimensions);
        body.put("metrics", metrics);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(token);
        HttpEntity<Map<String,Object>> req = new HttpEntity<>(body, headers);
        String url = "https://analyticsdata.googleapis.com/v1beta/properties/"+propertyId+":runReport";
        ResponseEntity<Map> resp = http.postForEntity(url, req, Map.class);

        if (!resp.getStatusCode().is2xxSuccessful() || resp.getBody()==null) return Collections.emptyList();
        Object rowsObj = resp.getBody().get("rows");
        if (!(rowsObj instanceof List)) return Collections.emptyList();
        @SuppressWarnings("unchecked") List<Map<String,Object>> rows = (List<Map<String,Object>>) rowsObj;

        List<Map<String,Object>> out = new ArrayList<>();
        for (Map<String,Object> row : rows){
            Map<String,Object> item = new LinkedHashMap<>();
            List<Map<String,String>> dims = (List<Map<String,String>>) row.get("dimensionValues");
            String d = valAt(dims, 0);
            if (d!=null && d.length()==8){ d = d.substring(0,4)+"-"+d.substring(4,6)+"-"+d.substring(6,8); }
            item.put("date", d);
            item.put("landingPage", valAt(dims, 1));
            List<Map<String,String>> mets = (List<Map<String,String>>) row.get("metricValues");
            item.put("users", (int)numAt(mets, 0));
            item.put("sessions", (int)numAt(mets, 1));
            item.put("conversions", (int)numAt(mets, 2));
            out.add(item);
        }
        return out;
    }
}
