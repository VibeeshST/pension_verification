package com.pension.verification.security;

import com.pension.verification.entity.User;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public final class CurrentUser {

    public static User get() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || !(auth.getPrincipal() instanceof AppUserDetails)) {
            return null;
        }
        return ((AppUserDetails) auth.getPrincipal()).getUser();
    }

    public static Long getId() {
        User u = get();
        return u != null ? u.getId() : null;
    }
}
