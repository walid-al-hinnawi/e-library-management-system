package com.testingSecurity.beCareful.feedback.impl;

import com.testingSecurity.beCareful.book.Book;
import com.testingSecurity.beCareful.book.BookRepository;
import com.testingSecurity.beCareful.borrow.BorrowRepository;
import com.testingSecurity.beCareful.borrow.BorrowStatus;
import com.testingSecurity.beCareful.feedback.Feedback;
import com.testingSecurity.beCareful.feedback.FeedbackMapper;
import com.testingSecurity.beCareful.feedback.FeedbackRepository;
import com.testingSecurity.beCareful.feedback.FeedbackService;
import com.testingSecurity.beCareful.feedback.request.CreateFeedbackRequest;
import com.testingSecurity.beCareful.feedback.response.BookRatingResponse;
import com.testingSecurity.beCareful.feedback.response.FeedbackResponse;
import com.testingSecurity.beCareful.user.User;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class FeedbackServiceImpl implements FeedbackService {

    private final FeedbackRepository feedbackRepository;
    private final BookRepository bookRepository;
    private final BorrowRepository borrowRepository;

    private User currentUser() {
        return (User) SecurityContextHolder.getContext()
                .getAuthentication()
                .getPrincipal();
    }

    private Book getBookOrThrow(String bookId) {
        return bookRepository.findById(bookId)
                .orElseThrow(() -> new EntityNotFoundException("Book not found"));
    }

    @Override
    public void addFeedback(String bookId, CreateFeedbackRequest request) {
        User user = currentUser();
        Book book = getBookOrThrow(bookId);

        boolean hasBorrowed =
                borrowRepository.existsByUserIdAndBookIdAndStatusIn(
                        user.getId(),
                        bookId,
                        List.of(BorrowStatus.APPROVED, BorrowStatus.RETURNED)
                );

        if (!hasBorrowed) {
            throw new IllegalStateException("You can only review books you borrowed");
        }

        boolean alreadyReviewed =
                feedbackRepository.existsByUserIdAndBookId(user.getId(), bookId);

        if (alreadyReviewed) {
            throw new IllegalStateException("You already submitted feedback for this book");
        }

        Feedback feedback = Feedback.builder()
                .user(user)
                .book(book)
                .rating(request.getRating())
                .comment(request.getComment())
                .build();

        feedbackRepository.save(feedback);
    }

    @Override
    public List<FeedbackResponse> getFeedbackForBook(String bookId) {
        getBookOrThrow(bookId);

        return feedbackRepository.findByBookIdOrderByCreatedDateDesc(bookId)
                .stream()
                .map(FeedbackMapper::toResponse)
                .toList();
    }

    @Override
    public BookRatingResponse getBookRating(String bookId) {
        getBookOrThrow(bookId);
        User user = currentUser();

        long count = feedbackRepository.countByBookId(bookId);
        Double average = feedbackRepository.averageRatingByBookId(bookId);
        boolean ratedByCurrentUser = feedbackRepository.existsByUserIdAndBookId(user.getId(), bookId);

        return BookRatingResponse.builder()
                .average(average == null ? 0.0 : Math.round(average * 10.0) / 10.0)
                .count(count)
                .ratedByCurrentUser(ratedByCurrentUser)
                .build();
    }
}
