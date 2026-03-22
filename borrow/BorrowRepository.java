package com.testingSecurity.beCareful.borrow;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface BorrowRepository extends JpaRepository<Borrow, String> {

    List<Borrow> findByUserIdOrderByRequestedAtDesc(String userId);

    long countByUserIdAndStatus(String userId, BorrowStatus status);

    long countByStatus(BorrowStatus status);

    boolean existsByUserIdAndStatus(String userId, BorrowStatus status);

    List<Borrow> findByBookIdAndStatus(String bookId, BorrowStatus status);

    boolean existsByBookIdAndStatus(String bookId, BorrowStatus status);
    boolean existsByBookId(String bookId);

    List<Borrow> findByStatusOrderByRequestedAtAsc(BorrowStatus status);

    List<Borrow> findByStatusAndExtensionRequestedTrueOrderByRequestedAtAsc(BorrowStatus status);

    boolean existsByUserIdAndBookIdAndStatusIn(String userId, String bookId, List<BorrowStatus> statuses);

    @Query("select b.book.id, count(b.id) from Borrow b where b.status in :statuses group by b.book.id")
    List<Object[]> countBorrowsByBookForStatuses(@Param("statuses") List<BorrowStatus> statuses);

    @Query("select b.book.id, b.book.name, count(b.id) as total from Borrow b where b.status in :statuses group by b.book.id, b.book.name order by total desc")
    List<Object[]> findTopBorrowedBook(@Param("statuses") List<BorrowStatus> statuses);

    @Query("select b.user.id, b.user.email, b.user.FirstName, b.user.LastName, count(b.id) as total from Borrow b where b.status in :statuses group by b.user.id, b.user.email, b.user.FirstName, b.user.LastName order by total desc")
    List<Object[]> findMostActiveUser(@Param("statuses") List<BorrowStatus> statuses);

    @Modifying
    @Query("delete from Borrow b where b.book.id = :bookId")
    void deleteAllByBookId(@Param("bookId") String bookId);
}
