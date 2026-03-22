package com.testingSecurity.beCareful.savedBook.impl;

import com.testingSecurity.beCareful.book.Book;
import com.testingSecurity.beCareful.book.BookRepository;
import com.testingSecurity.beCareful.savedBook.SavedBook;
import com.testingSecurity.beCareful.savedBook.SavedBookMapper;
import com.testingSecurity.beCareful.savedBook.SavedBookRepository;
import com.testingSecurity.beCareful.savedBook.SavedBookService;
import com.testingSecurity.beCareful.savedBook.response.SavedBookResponse;
import com.testingSecurity.beCareful.user.User;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class SavedBookServiceImpl implements SavedBookService {

    private final SavedBookRepository savedBookRepository;
    private final BookRepository bookRepository;

    // =========================
    // Helpers
    // =========================

    private User currentUser() {
        return (User) SecurityContextHolder.getContext()
                .getAuthentication()
                .getPrincipal();
    }

    private Book getBookOrThrow(String bookId) {
        return bookRepository.findById(bookId)
                .orElseThrow(() -> new EntityNotFoundException("Book not found"));
    }

    // =========================
    // Service methods
    // =========================

    @Override
    public void saveBook(String bookId) {
        User user = currentUser();
        Book book = getBookOrThrow(bookId);

        boolean alreadySaved =
                savedBookRepository.existsByUserIdAndBookId(user.getId(), bookId);

        if (alreadySaved) {
            throw new IllegalStateException("Book already saved");
        }

        SavedBook savedBook = SavedBook.builder()
                .user(user)
                .book(book)
                .savedAt(LocalDateTime.now())
                .build();

        savedBookRepository.save(savedBook);
    }

    @Override
    public void removeSavedBook(String bookId) {
        User user = currentUser();

        SavedBook savedBook = savedBookRepository
                .findByUserIdAndBookId(user.getId(), bookId)
                .orElseThrow(() -> new EntityNotFoundException("Saved book not found"));

        savedBookRepository.delete(savedBook);
    }

    @Override
    public List<SavedBookResponse> getMySavedBooks() {
        User user = currentUser();

        return savedBookRepository
                .findByUserIdOrderBySavedAtDesc(user.getId())
                .stream()
                .map(SavedBookMapper::toResponse)
                .toList();
    }
}
