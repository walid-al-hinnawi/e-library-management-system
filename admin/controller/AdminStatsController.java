package com.testingSecurity.beCareful.admin.controller;

import com.testingSecurity.beCareful.admin.response.AdminStatsResponse;
import com.testingSecurity.beCareful.book.BookRepository;
import com.testingSecurity.beCareful.borrow.BorrowRepository;
import com.testingSecurity.beCareful.borrow.BorrowStatus;
import com.testingSecurity.beCareful.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminStatsController {

    private final UserRepository userRepository;
    private final BookRepository bookRepository;
    private final BorrowRepository borrowRepository;

    @PreAuthorize("hasAnyRole('ADMIN','SUPER_ADMIN')")
    @GetMapping("/stats")
    public AdminStatsResponse stats() {
        long totalUsers = userRepository.count();
        long totalBooks = bookRepository.count();
        long activeBorrows = borrowRepository.countByStatus(BorrowStatus.APPROVED);

        String mostBorrowedBook = "-";
        try {
            List<Object[]> topBook = borrowRepository.findTopBorrowedBook(List.of(BorrowStatus.APPROVED, BorrowStatus.RETURNED));
            if (!topBook.isEmpty()) {
                mostBorrowedBook = String.valueOf(topBook.get(0)[1]);
            }
        } catch (Exception ignored) {
            mostBorrowedBook = "-";
        }

        String mostActiveUser = "-";
        try {
            List<Object[]> topUser = borrowRepository.findMostActiveUser(List.of(BorrowStatus.APPROVED, BorrowStatus.RETURNED));
            if (!topUser.isEmpty()) {
                String email = String.valueOf(topUser.get(0)[1]);
                String firstName = String.valueOf(topUser.get(0)[2]);
                String lastName = String.valueOf(topUser.get(0)[3]);
                String fullName = (firstName + " " + lastName).replace("null", "").trim();
                mostActiveUser = fullName.isBlank() ? email : fullName + " (" + email + ")";
            }
        } catch (Exception ignored) {
            mostActiveUser = "-";
        }

        return AdminStatsResponse.builder()
                .totalUsers(totalUsers)
                .totalBooks(totalBooks)
                .activeBorrows(activeBorrows)
                .mostBorrowedBook(mostBorrowedBook)
                .mostActiveUser(mostActiveUser)
                .build();
    }
}
