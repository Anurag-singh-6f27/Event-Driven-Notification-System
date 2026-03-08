package com.notification.notification_service.metrics;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.stereotype.Component;

@Component
public class NotificationMetrics {

    private final Counter kafkaRetryCounter;
    private final Counter dlqCounter;
    private final Counter notificationProcessed;

    public NotificationMetrics(MeterRegistry registry) {

        this.kafkaRetryCounter = registry.counter("kafka.retry.count");

        this.dlqCounter = registry.counter("kafka.dlq.count");

        this.notificationProcessed =
                registry.counter("notification.processed.count");
    }

    public void incrementRetry() {
        kafkaRetryCounter.increment();
    }

    public void incrementDLQ() {
        dlqCounter.increment();
    }

    public void incrementProcessed() {
        notificationProcessed.increment();
    }
}