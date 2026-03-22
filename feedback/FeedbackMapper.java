package com.testingSecurity.beCareful.feedback;

import com.testingSecurity.beCareful.feedback.response.FeedbackResponse;

public class FeedbackMapper {

    public static FeedbackResponse toResponse(Feedback feedback) {
        return FeedbackResponse.builder()
                .feedbackId(feedback.getId())
                .userName(feedback.getUser().getUsername())
                .rating(feedback.getRating())
                .comment(feedback.getComment())
                .createdAt(feedback.getCreatedDate())
                .build();
    }
}
