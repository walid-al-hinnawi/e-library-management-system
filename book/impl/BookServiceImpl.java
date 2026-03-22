package com.testingSecurity.beCareful.book.impl;

import com.testingSecurity.beCareful.book.Book;
import com.testingSecurity.beCareful.book.BookRepository;
import com.testingSecurity.beCareful.book.BookService;
import com.testingSecurity.beCareful.book.bookMapper;
import com.testingSecurity.beCareful.book.request.SaveBookRequest;
import com.testingSecurity.beCareful.book.request.UpdateBookRequest;
import com.testingSecurity.beCareful.book.response.BookResponse;
import com.testingSecurity.beCareful.category.Category;
import com.testingSecurity.beCareful.category.CategoryRepository;
import com.testingSecurity.beCareful.common.storage.FileStorageService;
import com.testingSecurity.beCareful.borrow.BorrowRepository;
import com.testingSecurity.beCareful.borrow.BorrowStatus;
import com.testingSecurity.beCareful.feedback.FeedbackRepository;
import com.testingSecurity.beCareful.savedBook.SavedBookRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;
import java.util.function.Predicate;

@RequiredArgsConstructor
@Service
public class BookServiceImpl implements BookService {

    private final FileStorageService fileStorageService;
    private final BookRepository bookRepository;
    private final BorrowRepository borrowRepository;
    private final SavedBookRepository savedBookRepository;
    private final FeedbackRepository feedbackRepository;
    private final CategoryRepository categoryRepository;

    @Override
    public List<BookResponse> findAll() {
        return findAll(null, null, null, null, null);
    }

    @Override
    public List<BookResponse> findAll(String search, String author, Boolean available, String sort, String category) {
        List<Book> books = bookRepository.findAll();

        Map<String, Long> activeBorrowByBook = toLongMap(borrowRepository.countBorrowsByBookForStatuses(List.of(BorrowStatus.APPROVED)));
        Map<String, Long> borrowCountByBook = toLongMap(borrowRepository.countBorrowsByBookForStatuses(List.of(BorrowStatus.APPROVED, BorrowStatus.RETURNED)));
        Map<String, Double> avgRatingByBook = toDoubleMap(feedbackRepository.averageRatingByBook());
        Map<String, Long> ratingCountByBook = toLongMap(feedbackRepository.countRatingsByBook());

        String qSearch = normalize(search);
        String qAuthor = normalize(author);
        String qCategory = normalize(category);

        Predicate<Book> predicate = b -> true;

        if (!qSearch.isBlank()) {
            predicate = predicate.and(b -> normalize(b.getName()).contains(qSearch));
        }
        if (!qAuthor.isBlank()) {
            predicate = predicate.and(b -> normalize(b.getAuthor()).contains(qAuthor));
        }
        if (!qCategory.isBlank()) {
            predicate = predicate.and(b -> {
                String bookCategory = b.getCategory() != null ? b.getCategory().getName() : "";
                return normalize(bookCategory).contains(qCategory);
            });
        }
        if (available != null) {
            predicate = predicate.and(b -> {
                long active = activeBorrowByBook.getOrDefault(b.getId(), 0L);
                boolean isAvailable = active == 0L;
                return available == isAvailable;
            });
        }

        Comparator<Book> comparator = Comparator.comparing(Book::getCreatedDate, Comparator.nullsLast(Comparator.reverseOrder()));
        String sortKey = normalize(sort);
        if ("mostborrowed".equals(sortKey)) {
            comparator = Comparator.comparing((Book b) -> borrowCountByBook.getOrDefault(b.getId(), 0L), Comparator.reverseOrder())
                    .thenComparing(Book::getCreatedDate, Comparator.nullsLast(Comparator.reverseOrder()));
        } else if ("highestrated".equals(sortKey)) {
            comparator = Comparator.comparing((Book b) -> avgRatingByBook.getOrDefault(b.getId(), 0.0), Comparator.reverseOrder())
                    .thenComparing((Book b) -> ratingCountByBook.getOrDefault(b.getId(), 0L), Comparator.reverseOrder())
                    .thenComparing(Book::getCreatedDate, Comparator.nullsLast(Comparator.reverseOrder()));
        }

        return books.stream()
                .filter(predicate)
                .sorted(comparator)
                .map(book -> toBookResponse(book, activeBorrowByBook, borrowCountByBook, avgRatingByBook, ratingCountByBook, false))
                .toList();
    }

    @Override
    public BookResponse findById(String id) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Book not found"));

        Map<String, Long> activeBorrowByBook = toLongMap(borrowRepository.countBorrowsByBookForStatuses(List.of(BorrowStatus.APPROVED)));
        Map<String, Long> borrowCountByBook = toLongMap(borrowRepository.countBorrowsByBookForStatuses(List.of(BorrowStatus.APPROVED, BorrowStatus.RETURNED)));
        Map<String, Double> avgRatingByBook = toDoubleMap(feedbackRepository.averageRatingByBook());
        Map<String, Long> ratingCountByBook = toLongMap(feedbackRepository.countRatingsByBook());

        return toBookResponse(book, activeBorrowByBook, borrowCountByBook, avgRatingByBook, ratingCountByBook, true);
    }

    @Override
    public BookResponse create(SaveBookRequest request) {
        Book book = bookMapper.toEntity(request);
        book.setCategory(resolveCategory(request.getCategory()));
        Book saved = bookRepository.save(book);
        return toBookResponse(saved, Map.of(), Map.of(), Map.of(), Map.of(), false);
    }

    @Override
    public BookResponse update(String id, UpdateBookRequest request) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Book not found"));

        bookMapper.updateEntity(book, request);
        book.setCategory(resolveCategory(request.getCategory()));
        Book saved = bookRepository.save(book);
        return toBookResponse(saved, Map.of(), Map.of(), Map.of(), Map.of(), false);
    }

    @Override
    @Transactional
    public void delete(String id) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Book not found"));

        if (borrowRepository.existsByBookId(id)) {
            throw new IllegalStateException("Cannot delete this book because borrow history exists.");
        }

        feedbackRepository.deleteAllByBookId(id);
        savedBookRepository.deleteAllByBookId(id);
        bookRepository.delete(book);

    }

    @Override
    public void uploadCover(String bookId, MultipartFile file) {

        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new EntityNotFoundException("Book not found"));

        String path = fileStorageService.saveBookCover(bookId, file);

        book.setBookCover(path);
        bookRepository.save(book);
    }

    private BookResponse toBookResponse(
            Book book,
            Map<String, Long> activeBorrowByBook,
            Map<String, Long> borrowCountByBook,
            Map<String, Double> avgRatingByBook,
            Map<String, Long> ratingCountByBook,
            boolean includeBookFile
    ) {
        BookResponse base = bookMapper.toResponse(book);
        long active = activeBorrowByBook.getOrDefault(book.getId(), 0L);

        return BookResponse.builder()
                .id(base.getId())
                .name(base.getName())
                .author(base.getAuthor())
                .description(base.getDescription())
                .isbn(base.getIsbn())
                .bookCover(normalizeBookCoverPath(base.getBookCover()))
                .bookFile(includeBookFile ? base.getBookFile() : null)
                .shareable(base.isShareable())
                .category(base.getCategory())
                .ratingAverage(round1(avgRatingByBook.getOrDefault(book.getId(), 0.0)))
                .ratingCount(ratingCountByBook.getOrDefault(book.getId(), 0L))
                .borrowCount(borrowCountByBook.getOrDefault(book.getId(), 0L))
                .available(active == 0L)
                .build();
    }

    private String normalizeBookCoverPath(String rawPath) {
        if (rawPath == null || rawPath.isBlank()) {
            return null;
        }

        String normalized = rawPath.trim().replace("\\", "/");
        if (normalized.startsWith("http://")
                || normalized.startsWith("https://")
                || normalized.startsWith("data:")) {
            return normalized;
        }

        int uploadsIndex = normalized.toLowerCase().indexOf("uploads/");
        if (uploadsIndex >= 0) {
            return "/" + normalized.substring(uploadsIndex);
        }

        if (normalized.startsWith("/")) {
            return normalized;
        }

        return "/uploads/book-covers/" + normalized;
    }

    private Category resolveCategory(String categoryName) {
        String normalized = (categoryName == null) ? "" : categoryName.trim();
        if (normalized.isBlank()) {
            return null;
        }

        return categoryRepository.findByNameIgnoreCase(normalized)
                .orElseGet(() -> categoryRepository.save(Category.builder().name(normalized).build()));
    }

    private String normalize(String value) {
        return value == null ? "" : value.trim().toLowerCase();
    }

    private double round1(double value) {
        return Math.round(value * 10.0) / 10.0;
    }

    private Map<String, Long> toLongMap(List<Object[]> rows) {
        Map<String, Long> map = new HashMap<>();
        for (Object[] row : rows) {
            if (row.length < 2) continue;
            map.put(String.valueOf(row[0]), ((Number) row[1]).longValue());
        }
        return map;
    }

    private Map<String, Double> toDoubleMap(List<Object[]> rows) {
        Map<String, Double> map = new HashMap<>();
        for (Object[] row : rows) {
            if (row.length < 2 || row[1] == null) continue;
            map.put(String.valueOf(row[0]), ((Number) row[1]).doubleValue());
        }
        return map;
    }
}
