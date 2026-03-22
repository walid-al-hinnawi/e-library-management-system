package com.testingSecurity.beCareful.feedback;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FeedbackRepository extends JpaRepository<Feedback, String> {

    List<Feedback> findByBookIdOrderByCreatedDateDesc(String bookId);

    boolean existsByUserIdAndBookId(String userId, String bookId);

    long countByBookId(String bookId);

    @Query("select avg(f.rating) from Feedback f where f.book.id = :bookId")
    Double averageRatingByBookId(@Param("bookId") String bookId);

    @Query("select f.book.id, avg(f.rating) from Feedback f group by f.book.id")
    List<Object[]> averageRatingByBook();

    @Query("select f.book.id, count(f.id) from Feedback f group by f.book.id")
    List<Object[]> countRatingsByBook();

    @Modifying
    @Query("delete from Feedback f where f.book.id = :bookId")
    void deleteAllByBookId(@Param("bookId") String bookId);
}
