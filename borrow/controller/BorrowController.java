package com.testingSecurity.beCareful.borrow.controller;

import com.testingSecurity.beCareful.borrow.BorrowService;
import com.testingSecurity.beCareful.borrow.request.BorrowRequest;
import com.testingSecurity.beCareful.borrow.request.RejectBorrowRequest;
import com.testingSecurity.beCareful.borrow.response.BorrowResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/library/borrows")
@RequiredArgsConstructor
public class BorrowController {

    private final BorrowService borrowService;

    @PreAuthorize("hasRole('USER')")
    @PostMapping("/{bookId}")
    public void requestBorrow(@PathVariable String bookId, @RequestBody @Valid BorrowRequest request) {
        borrowService.requestBorrow(bookId, request);
    }

    @PreAuthorize("hasRole('USER')")
    @PostMapping("/{borrowId}/return")
    public void returnBook(@PathVariable String borrowId) {
        borrowService.returnBook(borrowId);
    }

    @PreAuthorize("hasRole('USER')")
    @PostMapping("/{borrowId}/request-extension")
    public void requestExtension(@PathVariable String borrowId) {
        borrowService.requestExtension(borrowId);
    }

    @PreAuthorize("hasRole('USER')")
    @GetMapping("/me")
    public List<BorrowResponse> myBorrows() {
        return borrowService.findMyBorrows();
    }

    @PreAuthorize("hasAnyRole('ADMIN','LIBRARIAN')")
    @GetMapping("/pending")
    public List<BorrowResponse> pendingBorrows() {
        return borrowService.findAllPending();
    }

    @PreAuthorize("hasAnyRole('ADMIN','LIBRARIAN')")
    @PostMapping("/{borrowId}/approve")
    public void approveBorrow(@PathVariable String borrowId) {
        borrowService.approveBorrow(borrowId);
    }

    @PreAuthorize("hasAnyRole('ADMIN','LIBRARIAN')")
    @PostMapping("/{borrowId}/reject")
    public void rejectBorrow(@PathVariable String borrowId, @RequestBody @Valid RejectBorrowRequest request) {
        borrowService.rejectBorrow(borrowId, request.getReason());
    }

    @PreAuthorize("hasAnyRole('ADMIN','LIBRARIAN')")
    @PostMapping("/{borrowId}/approve-extension")
    public void approveExtension(@PathVariable String borrowId) {
        borrowService.approveExtension(borrowId);
    }
}
