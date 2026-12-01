package com.hostel.security;

import com.hostel.common.exception.ForbiddenException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public final class SecurityContextUtils {

    private SecurityContextUtils() {
    }

    public static UserPrincipal getCurrentPrincipal() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof UserPrincipal principal) {
            return principal;
        }
        throw new ForbiddenException("No authenticated user in security context");
    }

    public static UserPrincipal getCurrentPrincipalOrNull() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof UserPrincipal principal) {
            return principal;
        }
        return null;
    }

    public static Long getCurrentUserIdOrNull() {
        UserPrincipal principal = getCurrentPrincipalOrNull();
        return principal != null ? principal.getUserId() : null;
    }

    public static String getCurrentUsernameOrNull() {
        UserPrincipal principal = getCurrentPrincipalOrNull();
        return principal != null ? principal.getUsername() : null;
    }
}
