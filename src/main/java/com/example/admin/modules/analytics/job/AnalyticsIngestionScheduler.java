package com.example.admin.modules.analytics.job;

import com.example.admin.modules.analytics.config.AnalyticsCronHolder;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.Trigger;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.config.ScheduledTaskRegistrar;
import org.springframework.scheduling.support.CronTrigger;
import org.springframework.scheduling.annotation.SchedulingConfigurer;

@Configuration
@EnableScheduling
public class AnalyticsIngestionScheduler implements SchedulingConfigurer {
    private final AnalyticsIngestionJob job;
    private final AnalyticsCronHolder cronHolder;
    public AnalyticsIngestionScheduler(AnalyticsIngestionJob job, AnalyticsCronHolder cronHolder){ this.job = job; this.cronHolder = cronHolder; }

    @Override
    public void configureTasks(ScheduledTaskRegistrar taskRegistrar) {
        Runnable task = job::runDaily;
        Trigger trigger = triggerContext -> new CronTrigger(cronHolder.getCron()).nextExecutionTime(triggerContext);
        taskRegistrar.addTriggerTask(task, trigger);
    }
}

