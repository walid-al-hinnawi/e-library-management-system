package com.testingSecurity.beCareful.book.controller;

import com.testingSecurity.beCareful.book.BookService;
import com.testingSecurity.beCareful.book.request.SaveBookRequest;
import com.testingSecurity.beCareful.book.request.UpdateBookRequest;
import com.testingSecurity.beCareful.book.response.BookResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/v1/library/books")
@RequiredArgsConstructor
public class BookController {
    private final BookService bookService;

    @PreAuthorize("hasRole('LIBRARIAN')")
    @PostMapping
    public BookResponse createBook(@RequestBody @Valid SaveBookRequest request) {
        return bookService.create(request);
    }

    @PreAuthorize("hasRole('LIBRARIAN')")
    @PutMapping("/{id}")
    public BookResponse updateBook(
            @PathVariable String id,
            @RequestBody @Valid UpdateBookRequest request
    ) {
        return bookService.update(id, request);
    }

    @PreAuthorize("hasRole('LIBRARIAN')")
    @DeleteMapping("/{id}")
    public void deleteBook(@PathVariable String id) {
        bookService.delete(id);
    }

    @GetMapping("/{id}")
    public BookResponse findById(@PathVariable String id) {
        return bookService.findById(id);
    }

    @GetMapping
    public List<BookResponse> findAll(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String author,
            @RequestParam(required = false) Boolean available,
            @RequestParam(required = false) String sort,
            @RequestParam(required = false) String category
    ) {
        return bookService.findAll(search, author, available, sort, category);
    }

    @PreAuthorize("hasRole('LIBRARIAN')")
    @PostMapping(
            value = "/{id}/cover",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public void uploadBookCover(
            @PathVariable String id,
            @RequestParam("file") MultipartFile file
    ) {
        bookService.uploadCover(id, file);
    }
}
