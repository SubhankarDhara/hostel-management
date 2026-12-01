package com.hostel.security;

import com.hostel.common.exception.ForbiddenException;
import org.springframework.stereotype.Component;

@Component("hostelGuard")
public class HostelAccessGuard {

    public boolean isSuperAdmin() {
        return SecurityContextUtils.getCurrentPrincipal().isSuperAdmin();
    }

    public void requireSuperAdmin() {
        if (!isSuperAdmin()) {
            throw new ForbiddenException("Super Admin privileges are required for this operation");
        }
    }

    public boolean hasHostelAccess(Long hostelId) {
        return SecurityContextUtils.getCurrentPrincipal().hasHostelAccess(hostelId);
    }

    public boolean hasPermission(Long hostelId, String permissionCode) {
        return SecurityContextUtils.getCurrentPrincipal().hasHostelPermission(hostelId, permissionCode);
    }

    public void requireHostelAccess(Long hostelId) {
        if (!hasHostelAccess(hostelId)) {
            throw new ForbiddenException("You do not have access to hostel id: " + hostelId);
        }
    }

    public void requirePermission(Long hostelId, String permissionCode) {
        UserPrincipal principal = SecurityContextUtils.getCurrentPrincipal();
        if (!principal.hasHostelAccess(hostelId)) {
            throw new ForbiddenException("You do not have access to hostel id: " + hostelId);
        }
        if (!principal.hasHostelPermission(hostelId, permissionCode)) {
            throw new ForbiddenException("Missing permission '" + permissionCode + "' for hostel id: " + hostelId);
        }
    }
}
