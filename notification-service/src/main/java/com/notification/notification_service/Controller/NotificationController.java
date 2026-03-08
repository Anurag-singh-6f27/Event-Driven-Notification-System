package com.notification.notification_service.Controller;

import com.notification.notification_service.dto.NotificationRequest;
import com.notification.notification_service.entity.Notification;
import com.notification.notification_service.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @GetMapping("/{userId}")
    public List<Notification> getUserNotifications(@PathVariable String userId) {
        return notificationService.getUserNotifications(userId);
    }

    @PostMapping
    public ResponseEntity<String> publishNotification(@RequestBody NotificationRequest request) {

        try {

            notificationService.publishNotification(request);

            return ResponseEntity.ok("Notification event published successfully");

        } catch (Exception e) {

            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Failed to publish notification event");

        }
    }

    @GetMapping
    public List<Notification> getAllNotifications() {
        return notificationService.getAllNotifications();
    }

    @GetMapping("/redis/{userId}")
    public List<Notification> getRedisNotifications(@PathVariable String userId) {
        return notificationService.getRedisNotifications(userId);
    }
    @GetMapping("/redis/keys")
    public Set<String> getRedisKeys() {
        return notificationService.getRedisNotificationKeys();
    }
}
