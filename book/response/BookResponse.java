package com.testingSecurity.beCareful.book.response;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class BookResponse {

    private String id;
    private String name;
    private String author;
    private String description;
    private String isbn;
    private String bookCover;
    private String bookFile;
    private boolean shareable;
    private String category;
    private Double ratingAverage;
    private Long ratingCount;
    private Long borrowCount;
    private boolean available;
}
