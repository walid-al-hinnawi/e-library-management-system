package com.testingSecurity.beCareful.savedBook;

import com.testingSecurity.beCareful.savedBook.response.SavedBookResponse;

public class SavedBookMapper {
    public static SavedBookResponse toResponse(SavedBook savedBook) {
        return SavedBookResponse.builder()
                .bookId(savedBook.getBook().getId())
                .title(savedBook.getBook().getName())
                .author(savedBook.getBook().getAuthor())
                .bookCover(savedBook.getBook().getBookCover())
                .savedAt(savedBook.getSavedAt())
                .build();
    }
}
