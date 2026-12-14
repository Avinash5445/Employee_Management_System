package com.ems.security;

import com.ems.entity.User;
import com.ems.exception.ApiException;
import com.ems.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/** Resolves the authenticated user entity for the current request. */
@Component
@RequiredArgsConstructor
public class CurrentUser {
    private final UserRepository users;

    public User get() {
        Authentication a = SecurityContextHolder.getContext().getAuthentication();
        if (a == null || !a.isAuthenticated() || a instanceof AnonymousAuthenticationToken) {
            throw ApiException.unauthorized("Authentication required");
        }
        return users.findByEmailIgnoreCase(a.getName())
                .orElseThrow(() -> ApiException.unauthorized("User no longer exists"));
    }
}
