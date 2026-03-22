package com.testingSecurity.beCareful.feedback.response;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class BookRatingResponse {
    private double average;
    private long count;
    private boolean ratedByCurrentUser;
}
