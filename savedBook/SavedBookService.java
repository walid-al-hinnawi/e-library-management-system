package com.testingSecurity.beCareful.savedBook;

import com.testingSecurity.beCareful.savedBook.response.SavedBookResponse;

import java.util.List;

public interface SavedBookService {
    /**
     * Save a book for later (wishlist).
     * One user cannot save the same book twice.
     */
    void saveBook(String bookId);

    /**
     * Remove a book from saved list.
     */
    void removeSavedBook(String bookId);

    /**
     * Get current user's saved books.
     */
    List<SavedBookResponse> getMySavedBooks();
}
