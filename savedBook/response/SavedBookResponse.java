package com.testingSecurity.beCareful.savedBook.response;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class SavedBookResponse {

    private String bookId;
    private String title;
    private String author;
    private String bookCover;

    private LocalDateTime savedAt;
}
