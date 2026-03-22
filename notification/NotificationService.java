package com.testingSecurity.beCareful.notification;

import com.testingSecurity.beCareful.notification.response.NotificationResponse;

import java.util.List;

public interface NotificationService {

    List<NotificationResponse> getMyNotifications();

    void markAsRead(String notificationId);
    void deleteMyNotification(String notificationId);

    long countUnread();
    void deleteAllMyNotifications();

    void createNotification(
            String userId,
            NotificationType type,
            String message
    );
}
