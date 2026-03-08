package com.notification.notification_service.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.notification.notification_service.dto.NotificationRequest;
import com.notification.notification_service.entity.Notification;
import com.notification.notification_service.entity.ProcessedEvent;
import com.notification.notification_service.entity.enums.NotificationStatus;
import com.notification.notification_service.event.NotificationEvent;
import com.notification.notification_service.kafka.producer.NotificationProducer;
import com.notification.notification_service.repository.NotificationRepository;
import com.notification.notification_service.repository.ProcessedEventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.apache.kafka.clients.consumer.Consumer;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final NotificationProducer producer;
    private final RedisTemplate<String, Object> redisTemplate;
    private final ObjectMapper objectMapper;
    private final ProcessedEventRepository  processedEventRepository;
    private final ConsumerFactory<String, String> consumerFactory;

    @Transactional
    public void createNotification(NotificationEvent event) {

        // Check if event already processed
        if (processedEventRepository.existsById(event.getEventId())) {
            log.warn("Duplicate event ignored: {}", event.getEventId());
            return;
        }

        Notification notification = new Notification();

        notification.setUserId(event.getUserId());
        notification.setType(event.getType());
        notification.setMessage(event.getMessage());
        notification.setStatus(NotificationStatus.PENDING);
        notification.setCreatedAt(LocalDateTime.now());

        Notification saved = notificationRepository.save(notification);

        // Store processed event
        ProcessedEvent processedEvent = new ProcessedEvent();
        processedEvent.setEventId(event.getEventId());
        processedEvent.setProcessedAt(LocalDateTime.now());

        processedEventRepository.save(processedEvent);

        // Update Redis cache
        redisTemplate.opsForList().leftPush(
                "notifications:" + saved.getUserId(),
                saved
        );
    }

    public void publishNotification(NotificationRequest request) {

        NotificationEvent event = new NotificationEvent(
                UUID.randomUUID().toString(),
                request.getUserId(),
                request.getType(),
                request.getMessage()
        );

        producer.sendNotification(event);
    }
    public List<Notification> getUserNotifications(String userId) {

        String key = "notifications:" + userId;

        List<Object> cached = redisTemplate.opsForList().range(key, 0, -1);

        if (cached != null && !cached.isEmpty()) {

            return cached.stream()
                    .map(obj -> objectMapper.convertValue(obj, Notification.class))
                    .toList();
        }

        List<Notification> notifications =
                notificationRepository.findByUserId(userId);

        notifications.forEach(n ->
                redisTemplate.opsForList().rightPush(key, n)
        );

        return notifications;
    }

    public List<Notification> getAllNotifications() {
        return notificationRepository.findAll();
    }

    public List<String> getKafkaEvents() {

        List<String> events = new ArrayList<>();

        Consumer<String, String> consumer = consumerFactory.createConsumer();

        consumer.subscribe(Collections.singleton("notification-topic"));

        ConsumerRecords<String, String> records =
                consumer.poll(Duration.ofSeconds(2));

        for (ConsumerRecord<String, String> record : records) {
            events.add(record.value());
        }

        consumer.close();

        return events;
    }
    public List<Notification> getRedisNotifications(String userId) {

        String key = "notifications:" + userId;

        List<Object> cached = redisTemplate.opsForList().range(key, 0, -1);

        List<Notification> notifications = new ArrayList<>();

        if (cached != null) {
            for (Object obj : cached) {
                Notification notification =
                        objectMapper.convertValue(obj, Notification.class);
                notifications.add(notification);
            }
        }

        return notifications;
    }
    public Set<String> getRedisNotificationKeys() {

        return redisTemplate.keys("notifications:*");
    }
}