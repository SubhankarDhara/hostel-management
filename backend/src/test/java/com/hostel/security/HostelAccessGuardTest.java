package com.hostel.security;

import com.hostel.common.exception.ForbiddenException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class HostelAccessGuardTest {

    private final HostelAccessGuard guard = new HostelAccessGuard();

    @AfterEach
    void cleanup() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void superAdminHasAccessToAllHostelsAndPermissions() {
        UserPrincipal superAdmin = new UserPrincipal(
                1L, 1L, "superadmin", "hash", "Super Admin",
                true, true, Map.of(), Map.of()
        );
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(superAdmin, null, superAdmin.getAuthorities())
        );

        assertTrue(guard.isSuperAdmin());
        assertDoesNotThrow(() -> guard.requirePermission(99L, "PAYMENT:APPROVE"));
    }

    @Test
    void hostelScopedUserCannotAccessOtherHostelOrMissingPermission() {
        UserPrincipal manager = new UserPrincipal(
                2L, 1L, "mgr1", "hash", "Hostel 1 Manager",
                false, true,
                Map.of(1L, Set.of("HOSTEL_MANAGER")),
                Map.of(1L, Set.of("ROOM:VIEW", "ALLOCATION:CREATE"))
        );
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(manager, null, manager.getAuthorities())
        );

        assertDoesNotThrow(() -> guard.requirePermission(1L, "ALLOCATION:CREATE"));
        assertThrows(ForbiddenException.class, () -> guard.requirePermission(1L, "PAYMENT:APPROVE"));
        assertThrows(ForbiddenException.class, () -> guard.requirePermission(2L, "ROOM:VIEW"));
    }
}
