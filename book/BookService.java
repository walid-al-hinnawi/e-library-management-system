package com.testingSecurity.beCareful.book;

import com.testingSecurity.beCareful.book.request.SaveBookRequest;
import com.testingSecurity.beCareful.book.request.UpdateBookRequest;
import com.testingSecurity.beCareful.book.response.BookResponse;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface BookService {
    BookResponse create(SaveBookRequest request);

    List<BookResponse> findAll();

    List<BookResponse> findAll(String search, String author, Boolean available, String sort, String category);

    BookResponse findById(String id);

    BookResponse update(String id, UpdateBookRequest request);

    void delete(String id);

    void uploadCover(String bookId, MultipartFile file);
}
