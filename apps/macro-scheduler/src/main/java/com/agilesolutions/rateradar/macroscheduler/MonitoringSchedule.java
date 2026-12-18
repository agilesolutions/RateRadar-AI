package com.agilesolutions.rateradar.macroscheduler;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Initial scheduled trigger. Enable scheduling and wire the MCP investigation
 * service in the next implementation milestone.
 */
@Component
public class MonitoringSchedule {

    private static final Logger log =
            LoggerFactory.getLogger(MonitoringSchedule.class);

    @Scheduled(fixedDelayString = "${rateradar.monitoring.interval:300000}")
    public void triggerEconomicMonitoring() {
        log.info("Economic monitoring trigger fired");
    }
}
