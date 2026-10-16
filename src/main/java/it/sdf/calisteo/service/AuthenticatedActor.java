package it.sdf.calisteo.service;

import java.util.Optional;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

public final class AuthenticatedActor {

    private AuthenticatedActor() {
    }

    public static Long requireId() {
        return findId().orElseThrow(() -> new AccessDeniedException("Autenticazione richiesta"));
    }

    public static Optional<Long> findId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken
                || authentication.getName() == null || authentication.getName().isBlank()) {
            return Optional.empty();
        }
        try {
            return Optional.of(Long.valueOf(authentication.getName()));
        } catch (NumberFormatException exception) {
            throw new AccessDeniedException("Identità autenticata non valida");
        }
    }
}
