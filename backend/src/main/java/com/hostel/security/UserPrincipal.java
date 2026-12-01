package com.hostel.security;

import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.*;

@Getter
public class UserPrincipal implements UserDetails {

    private final Long userId;
    private final Long organizationId;
    private final String username;
    private final String password;
    private final String fullName;
    private final boolean superAdmin;
    private final boolean enabled;
    private final Map<Long, Set<String>> hostelRoles;
    private final Map<Long, Set<String>> hostelPermissions;
    private final Collection<? extends GrantedAuthority> authorities;

    public UserPrincipal(
            Long userId,
            Long organizationId,
            String username,
            String password,
            String fullName,
            boolean superAdmin,
            boolean enabled,
            Map<Long, Set<String>> hostelRoles,
            Map<Long, Set<String>> hostelPermissions
    ) {
        this.userId = userId;
        this.organizationId = organizationId;
        this.username = username;
        this.password = password;
        this.fullName = fullName;
        this.superAdmin = superAdmin;
        this.enabled = enabled;
        this.hostelRoles = hostelRoles;
        this.hostelPermissions = hostelPermissions;

        Set<GrantedAuthority> auths = new HashSet<>();
        if (superAdmin) {
            auths.add(new SimpleGrantedAuthority("ROLE_SUPER_ADMIN"));
        }
        hostelRoles.values().forEach(roles ->
                roles.forEach(r -> auths.add(new SimpleGrantedAuthority("ROLE_" + r))));
        hostelPermissions.values().forEach(perms ->
                perms.forEach(p -> auths.add(new SimpleGrantedAuthority(p))));
        this.authorities = Collections.unmodifiableSet(auths);
    }

    public boolean hasHostelAccess(Long hostelId) {
        if (superAdmin) {
            return true;
        }
        return hostelId != null && hostelRoles.containsKey(hostelId);
    }

    public boolean hasHostelPermission(Long hostelId, String permissionCode) {
        if (superAdmin) {
            return true;
        }
        if (hostelId == null || permissionCode == null) {
            return false;
        }
        return hostelPermissions.getOrDefault(hostelId, Set.of()).contains(permissionCode);
    }

    public Set<Long> getAccessibleHostelIds() {
        return Collections.unmodifiableSet(hostelRoles.keySet());
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return enabled;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }
}
