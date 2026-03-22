package com.testingSecurity.beCareful.notification.response;

import com.testingSecurity.beCareful.notification.NotificationType;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class NotificationResponse {

    private String notificationId;

    private NotificationType type;

    private String message;

    private boolean read;

    private LocalDateTime createdDate;
}
