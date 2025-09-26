package com.example.admin.modules.analytics.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "analytics")
public class AnalyticsProperties {
    private final Ga4 ga4 = new Ga4();
    private final Gsc gsc = new Gsc();
    private final Cache cache = new Cache();
    private final Ingestion ingestion = new Ingestion();

    public Ga4 getGa4() { return ga4; }
    public Gsc getGsc() { return gsc; }
    public Cache getCache() { return cache; }
    public Ingestion getIngestion() { return ingestion; }

    public static class Ga4 {
        private String propertyId;
        /** Service Account JSON content or path (optional) */
        private String credentialsJson;

        public String getPropertyId() { return propertyId; }
        public void setPropertyId(String propertyId) { this.propertyId = propertyId; }
        public String getCredentialsJson() { return credentialsJson; }
        public void setCredentialsJson(String credentialsJson) { this.credentialsJson = credentialsJson; }
    }

    public static class Gsc {
        private String siteUrl;
        private String credentialsJson;

        public String getSiteUrl() { return siteUrl; }
        public void setSiteUrl(String siteUrl) { this.siteUrl = siteUrl; }
        public String getCredentialsJson() { return credentialsJson; }
        public void setCredentialsJson(String credentialsJson) { this.credentialsJson = credentialsJson; }
    }

    public static class Cache {
        private int ttlSeconds = 600;

        public int getTtlSeconds() { return ttlSeconds; }
        public void setTtlSeconds(int ttlSeconds) { this.ttlSeconds = ttlSeconds; }
    }

    public static class Ingestion {
        private boolean enabled = true;
        private int days = 30;
        private String cron = "0 30 2 * * ?"; // 每天 02:30

        public boolean isEnabled() { return enabled; }
        public void setEnabled(boolean enabled) { this.enabled = enabled; }
        public int getDays() { return days; }
        public void setDays(int days) { this.days = days; }
        public String getCron() { return cron; }
        public void setCron(String cron) { this.cron = cron; }
    }
}
