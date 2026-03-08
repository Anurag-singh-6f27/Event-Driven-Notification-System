package com.notification.notification_service.dto;


import com.notification.notification_service.entity.enums.NotificationType;
import lombok.Data;

@Data
public class NotificationRequest {

    private String userId;

    private NotificationType type;

    private String message;
}