package com.testingSecurity.beCareful.feedback.controller;

import com.testingSecurity.beCareful.feedback.FeedbackService;
import com.testingSecurity.beCareful.feedback.request.CreateFeedbackRequest;
import com.testingSecurity.beCareful.feedback.response.BookRatingResponse;
import com.testingSecurity.beCareful.feedback.response.FeedbackResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/library/books/{bookId}")
@RequiredArgsConstructor
public class FeedbackController {


    private final FeedbackService feedbackService;

    @PreAuthorize("hasRole('USER')")
    @PostMapping("/feedback")
    public void addFeedback(
            @PathVariable String bookId,
            @RequestBody @Valid CreateFeedbackRequest request
    ) {
        feedbackService.addFeedback(bookId, request);
    }

    @GetMapping("/feedback")
    public List<FeedbackResponse> getFeedbackForBook(
            @PathVariable String bookId
    ) {
        return feedbackService.getFeedbackForBook(bookId);
    }

    @PreAuthorize("hasRole('USER')")
    @PostMapping("/rate")
    public void rateBook(@PathVariable String bookId, @RequestBody @Valid CreateFeedbackRequest request) {
        feedbackService.addFeedback(bookId, request);
    }

    @GetMapping("/rating")
    public BookRatingResponse getBookRating(@PathVariable String bookId) {
        return feedbackService.getBookRating(bookId);
    }
}
