package com.testingSecurity.beCareful.savedBook.controller;

import com.testingSecurity.beCareful.savedBook.SavedBookService;
import com.testingSecurity.beCareful.savedBook.response.SavedBookResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/library/users/me/saved-books")
@RequiredArgsConstructor
public class SavedBookController {

    private final SavedBookService savedBookService;

    // =========================
    // USER ACTIONS
    // =========================

    /**
     * Save a book for later (wishlist).
     */
    @PreAuthorize("hasRole('USER')")
    @PostMapping("/{bookId}")
    public void saveBook(@PathVariable String bookId) {
        savedBookService.saveBook(bookId);
    }

    /**
     * Remove a book from saved list.
     */
    @PreAuthorize("hasRole('USER')")
    @DeleteMapping("/{bookId}")
    public void removeSavedBook(@PathVariable String bookId) {
        savedBookService.removeSavedBook(bookId);
    }

    /**
     * Get current user's saved books.
     */
    @PreAuthorize("hasRole('USER')")
    @GetMapping
    public List<SavedBookResponse> getMySavedBooks() {
        return savedBookService.getMySavedBooks();
    }
}
