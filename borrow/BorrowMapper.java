package com.testingSecurity.beCareful.borrow;

import com.testingSecurity.beCareful.borrow.response.BorrowResponse;

import java.time.LocalDateTime;

public class BorrowMapper {

    public static BorrowResponse toResponse(Borrow borrow) {
        boolean overdue = borrow.getStatus() == BorrowStatus.APPROVED
                && borrow.getDueAt() != null
                && LocalDateTime.now().isAfter(borrow.getDueAt());

        return BorrowResponse.builder()
                .borrowId(borrow.getId())
                .userId(borrow.getUser().getId())
                .userEmail(borrow.getUser().getEmail())
                .userFirstName(borrow.getUser().getFirstName())
                .userLastName(borrow.getUser().getLastName())
                .bookId(borrow.getBook().getId())
                .bookTitle(borrow.getBook().getName())
                .bookAuthor(borrow.getBook().getAuthor())
                .status(borrow.getStatus())
                .canRead(borrow.getStatus() == BorrowStatus.APPROVED)
                .requestedDays(borrow.getRequestedDays())
                .requestedAt(borrow.getRequestedAt())
                .returnedAt(borrow.getReturnedAt())
                .dueAt(borrow.getDueAt())
                .overdue(overdue)
                .extensionRequested(borrow.isExtensionRequested())
                .extensionUsed(borrow.isExtensionUsed())
                .build();
    }
}
