package com.example.admin.modules.analytics.config;

import org.springframework.stereotype.Component;

/**
 * Holds cron expression for analytics ingestion job and allows runtime updates.
 */
@Component("analyticsCronHolder")
public class AnalyticsCronHolder {
    private volatile String cron = "0 30 2 * * ?";

    public AnalyticsCronHolder(AnalyticsProperties props){
        if (props != null && props.getIngestion() != null && props.getIngestion().getCron() != null) {
            this.cron = props.getIngestion().getCron();
        }
    }

    public String getCron() { return cron; }
    public void setCron(String cron) { if (cron!=null && !cron.trim().isEmpty()) this.cron = cron.trim(); }
}

