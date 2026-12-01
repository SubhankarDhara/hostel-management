package com.hostel.security;

import com.hostel.user.entity.Permission;
import com.hostel.user.entity.User;
import com.hostel.user.entity.UserHostelRole;
import com.hostel.user.repository.UserHostelRoleRepository;
import com.hostel.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;
    private final UserHostelRoleRepository userHostelRoleRepository;

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByUsernameIgnoreCase(username)
                .or(() -> userRepository.findByEmailIgnoreCase(username))
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));

        List<UserHostelRole> assignments = userHostelRoleRepository.findByUserIdAndActiveTrue(user.getId());

        Map<Long, Set<String>> hostelRoles = new HashMap<>();
        Map<Long, Set<String>> hostelPermissions = new HashMap<>();

        for (UserHostelRole uhr : assignments) {
            Long hostelId = uhr.getHostelId();
            hostelRoles.computeIfAbsent(hostelId, k -> new HashSet<>()).add(uhr.getRole().getCode());
            Set<String> perms = hostelPermissions.computeIfAbsent(hostelId, k -> new HashSet<>());
            for (Permission p : uhr.getRole().getPermissions()) {
                perms.add(p.getCode());
            }
        }

        boolean enabled = "ACTIVE".equalsIgnoreCase(user.getStatus());
        return new UserPrincipal(
                user.getId(),
                user.getOrganizationId(),
                user.getUsername(),
                user.getPasswordHash(),
                user.getFullName(),
                user.isSuperAdmin(),
                enabled,
                hostelRoles,
                hostelPermissions
        );
    }
}
