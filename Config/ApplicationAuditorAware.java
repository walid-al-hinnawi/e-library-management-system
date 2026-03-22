package com.testingSecurity.beCareful.Config;

import com.testingSecurity.beCareful.user.User;
import org.springframework.data.domain.AuditorAware;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;

public class ApplicationAuditorAware implements AuditorAware<String> {

    @Override
    public Optional<String> getCurrentAuditor() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        if (auth == null || !auth.isAuthenticated() || auth instanceof AnonymousAuthenticationToken) {
            return Optional.of("system");
        }

        Object principal = auth.getPrincipal();

        if (principal instanceof User user) {
            return Optional.ofNullable(user.getId()).map(Object::toString).or(() -> Optional.of("system"));
        }

        return Optional.of("system");
    }

}
