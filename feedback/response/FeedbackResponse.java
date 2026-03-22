package com.testingSecurity.beCareful.feedback.response;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class FeedbackResponse {

    private String feedbackId;

    private String userName;

    private int rating;

    private String comment;

    private LocalDateTime createdAt;
}
