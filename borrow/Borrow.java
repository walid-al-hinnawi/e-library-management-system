package com.testingSecurity.beCareful.borrow;

import com.testingSecurity.beCareful.book.Book;
import com.testingSecurity.beCareful.common.BaseEntity;
import com.testingSecurity.beCareful.user.User;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class Borrow extends BaseEntity {

    @ManyToOne(optional = false)
    private User user;

    @ManyToOne(optional = false)
    private Book book;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BorrowStatus status;

    @Column(nullable = false)
    private LocalDateTime requestedAt;

    private Integer requestedDays;
    private LocalDateTime approvedAt;
    private LocalDateTime dueAt;
    private boolean expiryReminderSent;

    private boolean extensionRequested;
    private boolean extensionUsed;
    private LocalDateTime extensionRequestedAt;
    private LocalDateTime extensionApprovedAt;

    private LocalDateTime returnedAt;
}
