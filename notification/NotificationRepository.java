package com.testingSecurity.beCareful.notification;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;


public interface NotificationRepository extends JpaRepository<Notification, String> {

    /**
     * Get all notifications for a user (latest first).
     */
    List<Notification> findByUserIdOrderByCreatedDateDesc(String userId);

    /**
     * Get unread notifications for a user.
     */
    List<Notification> findByUserIdAndIsReadFalseOrderByCreatedDateDesc(String userId);

    /**
     * Count unread notifications (badge counter).
     */
    long countByUserIdAndIsReadFalse(String userId);

    @Modifying
    @Query("delete from Notification n where n.user.id = :userId")
    void deleteAllByUserId(@Param("userId") String userId);
}
