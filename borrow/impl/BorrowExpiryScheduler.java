package com.testingSecurity.beCareful.borrow.impl;

import com.testingSecurity.beCareful.borrow.Borrow;
import com.testingSecurity.beCareful.borrow.BorrowRepository;
import com.testingSecurity.beCareful.borrow.BorrowStatus;
import com.testingSecurity.beCareful.notification.NotificationService;
import com.testingSecurity.beCareful.notification.NotificationType;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
public class BorrowExpiryScheduler {

    private final BorrowRepository borrowRepository;
    private final NotificationService notificationService;

    @Scheduled(fixedDelay = 60000)
    @Transactional
    public void processExpiry() {
        var approvedBorrows = borrowRepository.findByStatusOrderByRequestedAtAsc(BorrowStatus.APPROVED);
        LocalDateTime now = LocalDateTime.now();

        for (Borrow borrow : approvedBorrows) {
            LocalDateTime dueAt = borrow.getDueAt();
            if (dueAt == null && borrow.getApprovedAt() != null && borrow.getRequestedDays() != null) {
                dueAt = borrow.getApprovedAt().plusDays(borrow.getRequestedDays());
                borrow.setDueAt(dueAt);
            }
            if (dueAt == null) {
                continue;
            }

            if (!borrow.isExpiryReminderSent() && now.isAfter(dueAt.minusDays(1))) {
                notificationService.createNotification(
                        borrow.getUser().getId(),
                        NotificationType.BOOK_RETURNED,
                        "Reminder: \"" + borrow.getBook().getName() + "\" will expire soon."
                );
                borrow.setExpiryReminderSent(true);
            }

            if (!now.isBefore(dueAt)) {
                borrow.setStatus(BorrowStatus.RETURNED);
                borrow.setReturnedAt(now);
                notificationService.createNotification(
                        borrow.getUser().getId(),
                        NotificationType.BOOK_RETURNED,
                        "Auto return: \"" + borrow.getBook().getName() + "\" was returned after your selected period."
                );
            }
        }
    }
}

