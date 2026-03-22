package com.testingSecurity.beCareful.borrow;

import com.testingSecurity.beCareful.borrow.request.BorrowRequest;
import com.testingSecurity.beCareful.borrow.response.BorrowResponse;

import java.util.List;

public interface BorrowService {
    void requestBorrow(String bookId, BorrowRequest request);

    void returnBook(String borrowId);

    List<BorrowResponse> findMyBorrows();

    List<BorrowResponse> findAllPending();

    void approveBorrow(String borrowId);

    void rejectBorrow(String borrowId, String reason);

    void requestExtension(String borrowId);

    void approveExtension(String borrowId);
}
