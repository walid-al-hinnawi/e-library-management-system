package com.testingSecurity.beCareful.book.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateBookRequest {
    @NotBlank
    private String name;

    @NotBlank
    private String author;

    private String description;

    private String isbn;

    private String bookCover;

    private String bookFile;

    private boolean shareable;

    private String category;
}
