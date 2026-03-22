package com.testingSecurity.beCareful.book;

import com.testingSecurity.beCareful.book.request.SaveBookRequest;
import com.testingSecurity.beCareful.book.request.UpdateBookRequest;
import com.testingSecurity.beCareful.book.response.BookResponse;
import lombok.experimental.UtilityClass;

@UtilityClass
public class bookMapper {

    public Book toEntity(SaveBookRequest request) {
        return Book.builder()
                .name(request.getName())
                .author(request.getAuthor())
                .description(request.getDescription())
                .isbn(request.getIsbn())
                .bookCover(request.getBookCover())
                .bookFile(request.getBookFile())
                .shareable(request.isShareable())
                .build();
    }

    public void updateEntity(Book book, UpdateBookRequest request) {
        book.setName(request.getName());
        book.setAuthor(request.getAuthor());
        book.setDescription(request.getDescription());
        book.setIsbn(request.getIsbn());
        book.setBookCover(request.getBookCover());
        book.setBookFile(request.getBookFile());
        book.setShareable(request.isShareable());
    }

    public BookResponse toResponse(Book book) {
        return BookResponse.builder()
                .id(book.getId())
                .name(book.getName())
                .author(book.getAuthor())
                .description(book.getDescription())
                .isbn(book.getIsbn())
                .bookCover(book.getBookCover())
                .bookFile(book.getBookFile())
                .shareable(book.isShareable())
                .category(book.getCategory() != null ? book.getCategory().getName() : null)
                .build();
    }
}
