package com.testingSecurity.beCareful.auth.verification;

import com.testingSecurity.beCareful.user.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
@Slf4j
public class UnverifiedAccountCleanupScheduler {

    private final UserRepository userRepository;

    // Runs every hour and removes accounts that stayed unverified for over 24 hours.
    @Scheduled(cron = "0 0 * * * *")
    public void cleanupUnverifiedAccounts() {
        LocalDateTime cutoff = LocalDateTime.now().minusHours(24);
        long count = userRepository.deleteByEmailVerifiedFalseAndCreatedAtBefore(cutoff);
        if (count > 0) {
            log.info("Deleted {} unverified account(s) older than 24 hours.", count);
        }
    }
}
