package com.testingSecurity.beCareful.user;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;


public interface UserRepository extends JpaRepository<User, String> {

    boolean existsByEmailIgnoreCase(String email);

    Optional<User> findByEmailIgnoreCase(String email);
    boolean existsByPhoneNumber(String phoneNumber);
    boolean existsByPhoneNumberAndIdNot(String phoneNumber, String id);

    Optional<User> findByEmail(String adminEmail);
    Optional<User> findById(String id);
    List<User> findDistinctByRoles_Name(String roleName);
    long countByEmailVerifiedFalseAndCreatedAtBefore(LocalDateTime cutoff);
    long deleteByEmailVerifiedFalseAndCreatedAtBefore(LocalDateTime cutoff);
}
