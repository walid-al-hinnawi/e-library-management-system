package com.testingSecurity.beCareful.notification;

import com.testingSecurity.beCareful.notification.response.NotificationResponse;

public class NotificationMapper {

    public static NotificationResponse toResponse(Notification notification) {
        return NotificationResponse.builder()
                .notificationId(notification.getId())
                .message(notification.getMessage())
                .read(notification.isRead())
                .type(notification.getNotificationType())
                .createdDate(notification.getCreatedDate())
                .build();
    }
}
