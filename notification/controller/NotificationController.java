package com.testingSecurity.beCareful.notification.controller;

import com.testingSecurity.beCareful.notification.NotificationService;
import com.testingSecurity.beCareful.notification.response.NotificationResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/library/users/me/notifications")
@RequiredArgsConstructor
public class NotificationController {


    private final NotificationService notificationService;

    // =========================
    // USER ACTIONS
    // =========================

    /**
     * Get all notifications for the current user.
     */
    @PreAuthorize("hasRole('USER')")
    @GetMapping
    public List<NotificationResponse> getMyNotifications() {
        return notificationService.getMyNotifications();
    }

    /**
     * Get unread notification count (badge).
     */
    @PreAuthorize("hasRole('USER')")
    @GetMapping("/unread-count")
    public long countUnread() {
        return notificationService.countUnread();
    }

    /**
     * Mark a notification as read.
     */
    @PreAuthorize("hasRole('USER')")
    @PostMapping("/{notificationId}/read")
    public void markAsRead(@PathVariable String notificationId) {
        notificationService.markAsRead(notificationId);
    }

    @PreAuthorize("hasRole('USER')")
    @DeleteMapping("/{notificationId}")
    public void deleteMyNotification(@PathVariable String notificationId) {
        notificationService.deleteMyNotification(notificationId);
    }

    @PreAuthorize("hasRole('USER')")
    @DeleteMapping
    public void deleteAllMyNotifications() {
        notificationService.deleteAllMyNotifications();
    }
}
