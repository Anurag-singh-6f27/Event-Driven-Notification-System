package com.notification.notification_service.event;


import com.notification.notification_service.entity.enums.NotificationType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class NotificationEvent {

    private String eventId;
    private String userId;
    private NotificationType type;
    private String message;

}