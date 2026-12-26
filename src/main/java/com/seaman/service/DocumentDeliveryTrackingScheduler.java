package com.seaman.service;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "document.delivery.tracking", name = "enabled", havingValue = "true")
public class DocumentDeliveryTrackingScheduler {

    private final DocumentDeliveryTrackingService trackingService;

    @Scheduled(
            cron = "${document.delivery.tracking.cron}",
            zone = "${document.delivery.tracking.timezone}"
    )
    public void updateDeliveryStatuses() {
        trackingService.tryRun();
    }
}
