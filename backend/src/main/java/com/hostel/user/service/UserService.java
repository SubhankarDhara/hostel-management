package com.hostel.user.service;

import com.hostel.common.audit.AuditLogService;
import com.hostel.common.exception.BusinessRuleException;
import com.hostel.common.exception.ConflictException;
import com.hostel.common.exception.ResourceNotFoundException;
import com.hostel.common.response.PageResponse;
import com.hostel.security.HostelAccessGuard;
import com.hostel.user.dto.UserDtos;
import com.hostel.user.entity.Permission;
import com.hostel.user.entity.Role;
import com.hostel.user.entity.User;
import com.hostel.user.entity.UserHostelRole;
import com.hostel.user.repository.RoleRepository;
import com.hostel.user.repository.UserHostelRoleRepository;
import com.hostel.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserHostelRoleRepository userHostelRoleRepository;
    private final PasswordEncoder passwordEncoder;
    private final HostelAccessGuard hostelGuard;
    private final AuditLogService auditLogService;

    @Transactional
    public UserDtos.UserResponse createUser(UserDtos.CreateUserRequest req) {
        if (req.isSuperAdmin()) {
            hostelGuard.requireSuperAdmin();
        } else if (req.getInitialHostelId() != null) {
            hostelGuard.requirePermission(req.getInitialHostelId(), "USER:CREATE");
        } else {
            hostelGuard.requireSuperAdmin();
        }

        if (userRepository.existsByUsernameIgnoreCase(req.getUsername())) {
            throw new ConflictException("Username already exists: " + req.getUsername());
        }
        if (userRepository.existsByEmailIgnoreCase(req.getEmail())) {
            throw new ConflictException("Email already exists: " + req.getEmail());
        }

        User user = User.builder()
                .organizationId(req.getOrganizationId() != null ? req.getOrganizationId() : 1L)
                .username(req.getUsername().trim())
                .email(req.getEmail().trim().toLowerCase())
                .passwordHash(passwordEncoder.encode(req.getPassword()))
                .fullName(req.getFullName().trim())
                .phone(req.getPhone())
                .superAdmin(req.isSuperAdmin())
                .status("ACTIVE")
                .build();
        user = userRepository.save(user);

        if (req.getInitialHostelId() != null && req.getInitialRoleCode() != null) {
            assignHostelRoleInternal(user, req.getInitialHostelId(), req.getInitialRoleCode());
        }

        auditLogService.log(req.getInitialHostelId(), "USER", "CREATE", "User", user.getId(),
                "Created user " + user.getUsername());
        return toUserResponse(user);
    }

    @Transactional(readOnly = true)
    public PageResponse<UserDtos.UserResponse> listUsers(Long organizationId, Pageable pageable) {
        hostelGuard.requireSuperAdmin();
        Page<User> page = organizationId != null
                ? userRepository.findByOrganizationId(organizationId, pageable)
                : userRepository.findAll(pageable);
        return PageResponse.from(page.map(this::toUserResponse));
    }

    @Transactional(readOnly = true)
    public UserDtos.UserResponse getUser(Long userId) {
        hostelGuard.requireSuperAdmin();
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));
        return toUserResponse(user);
    }

    @Transactional
    public UserDtos.UserResponse updateUser(Long userId, UserDtos.UpdateUserRequest req) {
        hostelGuard.requireSuperAdmin();
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));

        if (req.getEmail() != null && !req.getEmail().equalsIgnoreCase(user.getEmail())) {
            if (userRepository.existsByEmailIgnoreCase(req.getEmail())) {
                throw new ConflictException("Email already in use: " + req.getEmail());
            }
            user.setEmail(req.getEmail().trim().toLowerCase());
        }
        if (req.getFullName() != null) {
            user.setFullName(req.getFullName().trim());
        }
        if (req.getPhone() != null) {
            user.setPhone(req.getPhone());
        }
        if (req.getStatus() != null) {
            user.setStatus(req.getStatus().toUpperCase());
        }
        return toUserResponse(userRepository.save(user));
    }

    @Transactional
    public UserDtos.HostelRoleResponse assignHostelRole(Long userId, UserDtos.AssignHostelRoleRequest req) {
        hostelGuard.requirePermission(req.getHostelId(), "USER:EDIT");
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));
        UserHostelRole saved = assignHostelRoleInternal(user, req.getHostelId(), req.getRoleCode());
        auditLogService.log(req.getHostelId(), "USER", "ASSIGN_ROLE", "UserHostelRole", saved.getId(),
                "Assigned role " + saved.getRole().getCode() + " to " + user.getUsername());
        return toHostelRoleResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<UserDtos.HostelRoleResponse> listHostelUsers(Long hostelId) {
        hostelGuard.requirePermission(hostelId, "USER:VIEW");
        return userHostelRoleRepository.findByHostelIdAndActiveTrue(hostelId)
                .stream()
                .map(this::toHostelRoleResponse)
                .toList();
    }

    @Transactional
    public void revokeHostelRole(Long hostelId, Long assignmentId) {
        hostelGuard.requirePermission(hostelId, "USER:EDIT");
        UserHostelRole assignment = userHostelRoleRepository.findById(assignmentId)
                .orElseThrow(() -> new ResourceNotFoundException("UserHostelRole", assignmentId));
        if (!assignment.getHostelId().equals(hostelId)) {
            throw new BusinessRuleException("Role assignment does not belong to hostel id: " + hostelId);
        }
        assignment.setActive(false);
        userHostelRoleRepository.save(assignment);
    }

    @Transactional(readOnly = true)
    public List<UserDtos.RoleResponse> listRoles() {
        return roleRepository.findAll().stream()
                .map(r -> {
                    UserDtos.RoleResponse dto = new UserDtos.RoleResponse();
                    dto.setId(r.getId());
                    dto.setCode(r.getCode());
                    dto.setName(r.getName());
                    dto.setDescription(r.getDescription());
                    dto.setPermissions(r.getPermissions().stream().map(Permission::getCode).collect(Collectors.toSet()));
                    return dto;
                })
                .toList();
    }

    private UserHostelRole assignHostelRoleInternal(User user, Long hostelId, String roleCode) {
        Role role = roleRepository.findByCode(roleCode.trim().toUpperCase())
                .orElseThrow(() -> new ResourceNotFoundException("Role not found: " + roleCode));

        UserHostelRole assignment = userHostelRoleRepository
                .findByUserIdAndHostelIdAndRoleId(user.getId(), hostelId, role.getId())
                .orElseGet(() -> UserHostelRole.builder()
                        .user(user)
                        .hostelId(hostelId)
                        .role(role)
                        .build());
        assignment.setActive(true);
        return userHostelRoleRepository.save(assignment);
    }

    private UserDtos.UserResponse toUserResponse(User u) {
        UserDtos.UserResponse dto = new UserDtos.UserResponse();
        dto.setId(u.getId());
        dto.setOrganizationId(u.getOrganizationId());
        dto.setUsername(u.getUsername());
        dto.setEmail(u.getEmail());
        dto.setFullName(u.getFullName());
        dto.setPhone(u.getPhone());
        dto.setSuperAdmin(u.isSuperAdmin());
        dto.setStatus(u.getStatus());
        return dto;
    }

    private UserDtos.HostelRoleResponse toHostelRoleResponse(UserHostelRole uhr) {
        UserDtos.HostelRoleResponse dto = new UserDtos.HostelRoleResponse();
        dto.setId(uhr.getId());
        dto.setUserId(uhr.getUser().getId());
        dto.setUsername(uhr.getUser().getUsername());
        dto.setFullName(uhr.getUser().getFullName());
        dto.setHostelId(uhr.getHostelId());
        dto.setRoleCode(uhr.getRole().getCode());
        dto.setRoleName(uhr.getRole().getName());
        dto.setActive(uhr.isActive());
        return dto;
    }
}
