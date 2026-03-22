package com.testingSecurity.beCareful.auth.verification;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface VerificationCodeRepository extends JpaRepository<VerificationCode, String> {

    Optional<VerificationCode> findTopByEmailIgnoreCaseAndChannelAndPurposeAndUsedFalseOrderByCreatedAtDesc(
            String email,
            VerificationChannel channel,
            VerificationPurpose purpose
    );

    Optional<VerificationCode> findTopByCodeAndChannelAndPurposeAndUsedFalseOrderByCreatedAtDesc(
            String code,
            VerificationChannel channel,
            VerificationPurpose purpose
    );

    void deleteByEmailIgnoreCaseAndChannelAndPurposeAndUsedFalse(
            String email,
            VerificationChannel channel,
            VerificationPurpose purpose
    );
}
