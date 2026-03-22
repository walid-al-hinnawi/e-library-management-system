package com.testingSecurity.beCareful.notification.impl;

import com.testingSecurity.beCareful.notification.*;
import com.testingSecurity.beCareful.notification.response.NotificationResponse;
import com.testingSecurity.beCareful.user.User;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;


    private User currentUser() {
        return (User) SecurityContextHolder.getContext()
                .getAuthentication()
                .getPrincipal();
    }

    private Notification getNotificationOrThrow(String notificationId) {
        return notificationRepository.findById(notificationId)
                .orElseThrow(() -> new EntityNotFoundException("Notification not found"));
    }


    @Override
    public List<NotificationResponse> getMyNotifications() {
        User user = currentUser();

        return notificationRepository
                .findByUserIdOrderByCreatedDateDesc(user.getId())
                .stream()
                .map(NotificationMapper::toResponse)
                .toList();
    }

    @Override
    public void markAsRead(String notificationId) {
        User user = currentUser();
        Notification notification = getNotificationOrThrow(notificationId);

        if (!notification.getUser().getId().equals(user.getId())) {
            throw new IllegalStateException("You cannot modify this notification");
        }

        if (!notification.isRead()) {
            notification.setRead(true);
            notificationRepository.save(notification);
        }
    }

    @Override
    public void deleteMyNotification(String notificationId) {
        User user = currentUser();
        Notification notification = getNotificationOrThrow(notificationId);
        if (!notification.getUser().getId().equals(user.getId())) {
            throw new IllegalStateException("You cannot delete this notification");
        }
        notificationRepository.delete(notification);
    }

    @Override
    public long countUnread() {
        User user = currentUser();
        return notificationRepository.countByUserIdAndIsReadFalse(user.getId());
    }

    @Override
    public void deleteAllMyNotifications() {
        User user = currentUser();
        notificationRepository.deleteAllByUserId(user.getId());
    }

    @Override
    public void createNotification(
            String userId,
            NotificationType type,
            String message
    ) {
        Notification notification = Notification.builder()
                .user(User.builder().id(userId).build()) // reference only
                .notificationType(type)
                .message(message)
                .isRead(false)
                .build();

        notificationRepository.save(notification);
    }

}
