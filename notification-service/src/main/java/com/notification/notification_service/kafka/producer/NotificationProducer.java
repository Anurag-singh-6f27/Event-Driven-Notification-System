package com.notification.notification_service.kafka.producer;

import com.notification.notification_service.event.NotificationEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class NotificationProducer {

    private final KafkaTemplate<String, NotificationEvent> kafkaTemplate;

    private static final String TOPIC = "notification-topic";

    public void sendNotification(NotificationEvent event) {

        kafkaTemplate.send(TOPIC, event);

    }
}