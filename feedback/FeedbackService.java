package com.testingSecurity.beCareful.feedback;

import com.testingSecurity.beCareful.feedback.request.CreateFeedbackRequest;
import com.testingSecurity.beCareful.feedback.response.BookRatingResponse;
import com.testingSecurity.beCareful.feedback.response.FeedbackResponse;

import java.util.List;

public interface FeedbackService {
    void addFeedback(String bookId, CreateFeedbackRequest request);

    List<FeedbackResponse> getFeedbackForBook(String bookId);

    BookRatingResponse getBookRating(String bookId);
}
