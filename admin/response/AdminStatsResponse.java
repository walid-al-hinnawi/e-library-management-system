package com.testingSecurity.beCareful.admin.response;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class AdminStatsResponse {
    private long totalUsers;
    private long totalBooks;
    private long activeBorrows;
    private String mostBorrowedBook;
    private String mostActiveUser;
}
