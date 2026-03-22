package com.testingSecurity.beCareful.borrow.impl;

import com.testingSecurity.beCareful.book.Book;
import com.testingSecurity.beCareful.book.BookRepository;
import com.testingSecurity.beCareful.borrow.*;
import com.testingSecurity.beCareful.borrow.request.BorrowRequest;
import com.testingSecurity.beCareful.borrow.response.BorrowResponse;
import com.testingSecurity.beCareful.notification.NotificationService;
import com.testingSecurity.beCareful.notification.NotificationType;
import com.testingSecurity.beCareful.user.User;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class BorrowServiceImpl implements BorrowService {
    private final BorrowRepository borrowRepository;
    private final BookRepository bookRepository;
    private final NotificationService notificationService;

    private User currentUser() {
        return (User) SecurityContextHolder.getContext()
                .getAuthentication()
                .getPrincipal();
    }

    private Borrow getBorrowOrThrow(String borrowId) {
        return borrowRepository.findById(borrowId)
                .orElseThrow(() -> new EntityNotFoundException("Borrow not found"));
    }

    private Book getBookOrThrow(String bookId) {
        return bookRepository.findById(bookId)
                .orElseThrow(() -> new EntityNotFoundException("Book not found"));
    }

    @Override
    public void requestBorrow(String bookId, BorrowRequest request) {
        User user = currentUser();
        Book book = getBookOrThrow(bookId);

        long approvedCount = borrowRepository.countByUserIdAndStatus(
                user.getId(),
                BorrowStatus.APPROVED
        );
        if (approvedCount >= 2) {
            throw new IllegalStateException("Borrow limit reached. Return a book first.");
        }
        boolean hasAnyPending = borrowRepository.existsByUserIdAndStatus(user.getId(), BorrowStatus.PENDING);
        if (hasAnyPending) {
            throw new IllegalStateException("You already have a pending request. Wait for approval first.");
        }

        boolean hasPendingOrApprovedForSameBook =
                borrowRepository.existsByUserIdAndBookIdAndStatusIn(
                        user.getId(),
                        bookId,
                        List.of(BorrowStatus.PENDING, BorrowStatus.APPROVED)
                );
        if (hasPendingOrApprovedForSameBook) {
            throw new IllegalStateException("You already have an active request for this book.");
        }

        Borrow borrow = Borrow.builder()
                .user(user)
                .book(book)
                .status(BorrowStatus.PENDING)
                .requestedAt(LocalDateTime.now())
                .requestedDays(request.getRequestedDays())
                .expiryReminderSent(false)
                .extensionRequested(false)
                .extensionUsed(false)
                .build();

        borrowRepository.save(borrow);
    }

    @Override
    public void returnBook(String borrowId) {
        User user = currentUser();
        Borrow borrow = getBorrowOrThrow(borrowId);

        if (!borrow.getUser().getId().equals(user.getId())) {
            throw new IllegalStateException("You cannot return this borrow");
        }

        if (borrow.getStatus() != BorrowStatus.APPROVED) {
            throw new IllegalStateException("Only approved borrows can be returned");
        }

        borrow.setStatus(BorrowStatus.RETURNED);
        borrow.setReturnedAt(LocalDateTime.now());
        borrowRepository.save(borrow);

        notificationService.createNotification(
                user.getId(),
                NotificationType.BOOK_RETURNED,
                "You successfully returned \"" + borrow.getBook().getName() + "\"."
        );

    }

    @Override
    public List<BorrowResponse> findMyBorrows() {
        User user = currentUser();
        return borrowRepository.findByUserIdOrderByRequestedAtDesc(user.getId())
                .stream()
                .map(BorrowMapper::toResponse)
                .toList();
    }

    @Override
    public void approveBorrow(String borrowId) {
        Borrow borrow = getBorrowOrThrow(borrowId);

        if (borrow.getStatus() != BorrowStatus.PENDING) {
            throw new IllegalStateException("Borrow is not pending");
        }

        long approvedCount =
                borrowRepository.countByUserIdAndStatus(
                        borrow.getUser().getId(),
                        BorrowStatus.APPROVED
                );

        if (approvedCount >= 2) {
            throw new IllegalStateException("User reached max borrow limit");
        }

        boolean bookAlreadyBorrowed =
                borrowRepository.existsByBookIdAndStatus(
                        borrow.getBook().getId(),
                        BorrowStatus.APPROVED
                );

        if (bookAlreadyBorrowed) {
            throw new IllegalStateException("Book is already borrowed");
        }

        LocalDateTime approvedAt = LocalDateTime.now();
        int requestedDays = borrow.getRequestedDays() == null ? 1 : borrow.getRequestedDays();

        borrow.setStatus(BorrowStatus.APPROVED);
        borrow.setApprovedAt(approvedAt);
        borrow.setDueAt(approvedAt.plusDays(requestedDays));
        borrow.setExpiryReminderSent(false);
        borrow.setExtensionRequested(false);
        borrow.setExtensionUsed(false);
        borrowRepository.save(borrow);

        borrowRepository.findByBookIdAndStatus(
                        borrow.getBook().getId(),
                        BorrowStatus.PENDING
                )
                .forEach(other -> {
                    if (!other.getId().equals(borrowId)) {
                        other.setStatus(BorrowStatus.REJECTED);
                        borrowRepository.save(other);
                    }
                });

        notificationService.createNotification(
                borrow.getUser().getId(),
                NotificationType.BORROW_APPROVED,
                "Your request to borrow \"" + borrow.getBook().getName() + "\" was approved."
        );

    }

    @Override
    public void rejectBorrow(String borrowId, String reason) {
        Borrow borrow = getBorrowOrThrow(borrowId);

        if (borrow.getStatus() != BorrowStatus.PENDING) {
            throw new IllegalStateException("Borrow is not pending");
        }

        borrow.setStatus(BorrowStatus.REJECTED);
        notificationService.createNotification(
                borrow.getUser().getId(),
                NotificationType.BORROW_REJECTED,
                "Your request to borrow \"" + borrow.getBook().getName() + "\" was rejected. Reason: " + reason
        );

        borrowRepository.save(borrow);
    }

    @Override
    public void requestExtension(String borrowId) {
        User user = currentUser();
        Borrow borrow = getBorrowOrThrow(borrowId);

        if (!borrow.getUser().getId().equals(user.getId())) {
            throw new IllegalStateException("You cannot request extension for this borrow");
        }
        if (borrow.getStatus() != BorrowStatus.APPROVED) {
            return;
        }
        if (borrow.isExtensionUsed() || borrow.isExtensionRequested()) {
            return;
        }

        LocalDateTime dueAt = borrow.getDueAt();
        if (dueAt == null) {
            LocalDateTime base = borrow.getApprovedAt() != null ? borrow.getApprovedAt() : borrow.getRequestedAt();
            int days = borrow.getRequestedDays() != null ? borrow.getRequestedDays() : 1;
            if (base != null) {
                dueAt = base.plusDays(days);
                borrow.setDueAt(dueAt);
            }
        }
        if (dueAt == null || !LocalDateTime.now().isBefore(dueAt)) {
            return;
        }

        borrow.setExtensionRequested(true);
        borrow.setExtensionRequestedAt(LocalDateTime.now());
        borrowRepository.save(borrow);

        notificationService.createNotification(
                borrow.getUser().getId(),
                NotificationType.BOOK_RETURNED,
                "Extension request sent for \"" + borrow.getBook().getName() + "\"."
        );
    }

    @Override
    public void approveExtension(String borrowId) {
        Borrow borrow = getBorrowOrThrow(borrowId);

        if (borrow.getStatus() != BorrowStatus.APPROVED) {
            throw new IllegalStateException("Only approved borrows can be extended");
        }
        if (!borrow.isExtensionRequested()) {
            throw new IllegalStateException("No extension request for this borrow");
        }
        if (borrow.isExtensionUsed()) {
            throw new IllegalStateException("Extension already used for this borrow");
        }

        LocalDateTime baseDue = borrow.getDueAt();
        if (baseDue == null && borrow.getApprovedAt() != null && borrow.getRequestedDays() != null) {
            baseDue = borrow.getApprovedAt().plusDays(borrow.getRequestedDays());
        }
        if (baseDue == null) {
            throw new IllegalStateException("Cannot determine due date for extension");
        }

        borrow.setDueAt(baseDue.plusDays(3));
        borrow.setExtensionRequested(false);
        borrow.setExtensionUsed(true);
        borrow.setExtensionApprovedAt(LocalDateTime.now());
        borrow.setExpiryReminderSent(false);
        borrowRepository.save(borrow);

        notificationService.createNotification(
                borrow.getUser().getId(),
                NotificationType.BOOK_RETURNED,
                "Extension approved for \"" + borrow.getBook().getName() + "\" (+3 days)."
        );
    }

    @Override
    public List<BorrowResponse> findAllPending() {
        List<Borrow> all = new ArrayList<>();
        all.addAll(borrowRepository.findByStatusOrderByRequestedAtAsc(BorrowStatus.PENDING));
        all.addAll(borrowRepository.findByStatusAndExtensionRequestedTrueOrderByRequestedAtAsc(BorrowStatus.APPROVED));

        return all.stream()
                .map(BorrowMapper::toResponse)
                .toList();
    }
}

