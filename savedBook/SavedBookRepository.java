package com.testingSecurity.beCareful.savedBook;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SavedBookRepository extends JpaRepository<SavedBook, String> {

    // Check if user already saved this book
    boolean existsByUserIdAndBookId(String userId, String bookId);

    // Get all saved books for a user
    List<SavedBook> findByUserIdOrderBySavedAtDesc(String userId);

    // Find a specific saved book (for delete)
    Optional<SavedBook> findByUserIdAndBookId(String userId, String bookId);

    @Modifying
    @Query("delete from SavedBook s where s.book.id = :bookId")
    void deleteAllByBookId(@Param("bookId") String bookId);
}
