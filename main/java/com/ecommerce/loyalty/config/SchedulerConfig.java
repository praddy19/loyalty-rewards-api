package com.ecommerce.loyalty.config;

import com.ecommerce.loyalty.service.LoyaltyService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.Scheduled;

@Configuration
@RequiredArgsConstructor
@Slf4j
public class SchedulerConfig {

    private final LoyaltyService loyaltyService;

    /**
     * Scheduled job to mark expired points daily at midnight
     */
    @Scheduled(cron = "0 0 0 * * *") // Run at midnight every day
    public void markExpiredPointsJob() {
        log.info("Starting scheduled job to mark expired points");
        loyaltyService.markExpiredPoints();
        log.info("Completed scheduled job to mark expired points");
    }
}