package com.notification.notification_service.kafka.consumer;

import com.notification.notification_service.event.NotificationEvent;
import com.notification.notification_service.metrics.NotificationMetrics;
import com.notification.notification_service.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class NotificationConsumer {

    private final NotificationService notificationService;
    private final NotificationMetrics metrics;

    @KafkaListener(
            topics = "notification-topic",
            groupId = "notification-group"
    )
    public void consume(NotificationEvent event) {

        log.info("Consumed notification event: {}", event);

        try {

            notificationService.createNotification(event);

            metrics.incrementProcessed();

            log.info("Notification processed successfully for userId={}", event.getUserId());

        } catch (Exception ex) {

            log.error("Error processing notification event: {}", event, ex);

            throw ex;
        }
    }
}