package com.hostel.auth.service;

import com.hostel.auth.dto.*;
import com.hostel.auth.entity.RefreshToken;
import com.hostel.auth.repository.RefreshTokenRepository;
import com.hostel.common.audit.AuditLogService;
import com.hostel.common.exception.BusinessRuleException;
import com.hostel.common.exception.ConflictException;
import com.hostel.common.exception.ResourceNotFoundException;
import com.hostel.config.AppProperties;
import com.hostel.hostel.entity.Hostel;
import com.hostel.hostel.enums.HostelType;
import com.hostel.hostel.repository.HostelRepository;
import com.hostel.security.CustomUserDetailsService;
import com.hostel.security.JwtService;
import com.hostel.security.SecurityContextUtils;
import com.hostel.security.UserPrincipal;
import com.hostel.student.entity.Student;
import com.hostel.student.enums.Gender;
import com.hostel.student.enums.StudentStatus;
import com.hostel.student.repository.StudentRepository;
import com.hostel.user.entity.Role;
import com.hostel.user.entity.User;
import com.hostel.user.entity.UserHostelRole;
import com.hostel.user.repository.RoleRepository;
import com.hostel.user.repository.UserHostelRoleRepository;
import com.hostel.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final CustomUserDetailsService userDetailsService;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserHostelRoleRepository userHostelRoleRepository;
    private final HostelRepository hostelRepository;
    private final StudentRepository studentRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final AppProperties appProperties;
    private final AuditLogService auditLogService;

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    @Transactional
    public AuthResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );

        UserPrincipal principal = (UserPrincipal) authentication.getPrincipal();
        User user = userRepository.findById(principal.getUserId())
                .orElseThrow(() -> new BusinessRuleException("User account not found"));
        user.setLastLoginAt(Instant.now());
        userRepository.save(user);

        String accessToken = jwtService.generateAccessToken(principal);
        RefreshToken refreshToken = issueRefreshToken(user);

        auditLogService.log(null, "AUTH", "LOGIN", "User", user.getId(), "User logged in: " + user.getUsername());

        return buildAuthResponse(principal, accessToken, refreshToken.getToken());
    }

    @Transactional
    public AuthResponse signup(SignupRequest request) {
        String username = request.getUsername().trim();
        String email = request.getEmail().trim().toLowerCase();

        if (userRepository.existsByUsernameIgnoreCase(username)) {
            throw new ConflictException("Username already exists: " + username);
        }
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new ConflictException("Email already exists: " + email);
        }

        Hostel targetHostel = null;
        if (request.getHostelId() != null) {
            targetHostel = hostelRepository.findById(request.getHostelId())
                    .orElseThrow(() -> new ResourceNotFoundException("Hostel", request.getHostelId()));
            if (!"ACTIVE".equalsIgnoreCase(targetHostel.getStatus())) {
                throw new BusinessRuleException("Selected hostel is not active");
            }
            if (request.getGender() != null) {
                if (targetHostel.getHostelType() == HostelType.BOYS && request.getGender() != Gender.MALE) {
                    throw new BusinessRuleException("Selected boys hostel only accepts MALE students");
                }
                if (targetHostel.getHostelType() == HostelType.GIRLS && request.getGender() != Gender.FEMALE) {
                    throw new BusinessRuleException("Selected girls hostel only accepts FEMALE students");
                }
            }
        }

        User user = User.builder()
                .organizationId(targetHostel != null ? targetHostel.getOrganizationId() : 1L)
                .username(username)
                .email(email)
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .fullName(request.getFullName().trim())
                .phone(request.getPhone())
                .superAdmin(false)
                .status("ACTIVE")
                .lastLoginAt(Instant.now())
                .build();
        user = userRepository.save(user);

        if (targetHostel != null) {
            Role studentRole = roleRepository.findByCode("STUDENT")
                    .orElseThrow(() -> new BusinessRuleException("STUDENT role is not configured"));
            userHostelRoleRepository.save(UserHostelRole.builder()
                    .user(user)
                    .hostelId(targetHostel.getId())
                    .role(studentRole)
                    .active(true)
                    .build());

            String[] nameParts = user.getFullName().split("\\s+", 2);
            String firstName = nameParts[0];
            String lastName = nameParts.length > 1 ? nameParts[1] : "-";
            Gender resolvedGender = request.getGender() != null ? request.getGender()
                    : (targetHostel.getHostelType() == HostelType.GIRLS ? Gender.FEMALE : Gender.MALE);

            studentRepository.save(Student.builder()
                    .hostelId(targetHostel.getId())
                    .userId(user.getId())
                    .studentCode("STU-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase())
                    .firstName(firstName)
                    .lastName(lastName)
                    .gender(resolvedGender)
                    .email(user.getEmail())
                    .phone(request.getPhone() != null && !request.getPhone().isBlank() ? request.getPhone().trim() : "N/A")
                    .status(StudentStatus.ACTIVE)
                    .build());
        }

        UserPrincipal principal = (UserPrincipal) userDetailsService.loadUserByUsername(user.getUsername());
        String accessToken = jwtService.generateAccessToken(principal);
        RefreshToken refreshToken = issueRefreshToken(user);

        auditLogService.log(targetHostel != null ? targetHostel.getId() : null, "AUTH", "SIGNUP",
                "User", user.getId(), "New student signup: " + user.getUsername());

        return buildAuthResponse(principal, accessToken, refreshToken.getToken());
    }

    @Transactional(readOnly = true)
    public List<PublicHostelInfo> listPublicHostels() {
        return hostelRepository.findAll().stream()
                .filter(h -> "ACTIVE".equalsIgnoreCase(h.getStatus()))
                .map(h -> PublicHostelInfo.builder()
                        .id(h.getId())
                        .code(h.getCode())
                        .name(h.getName())
                        .hostelType(h.getHostelType())
                        .city(h.getCity())
                        .build())
                .toList();
    }

    @Transactional
    public AuthResponse refresh(RefreshTokenRequest request) {
        RefreshToken existing = refreshTokenRepository.findByTokenAndRevokedFalse(request.getRefreshToken())
                .orElseThrow(() -> new BusinessRuleException("Invalid refresh token"));

        if (existing.getExpiresAt().isBefore(Instant.now())) {
            existing.setRevoked(true);
            refreshTokenRepository.save(existing);
            throw new BusinessRuleException("Refresh token has expired");
        }

        existing.setRevoked(true);
        refreshTokenRepository.save(existing);

        User user = existing.getUser();
        UserPrincipal principal = (UserPrincipal) userDetailsService.loadUserByUsername(user.getUsername());
        if (!principal.isEnabled()) {
            throw new BusinessRuleException("User account is disabled");
        }

        String accessToken = jwtService.generateAccessToken(principal);
        RefreshToken nextRefresh = issueRefreshToken(user);

        return buildAuthResponse(principal, accessToken, nextRefresh.getToken());
    }

    @Transactional
    public void logout(RefreshTokenRequest request) {
        refreshTokenRepository.findByTokenAndRevokedFalse(request.getRefreshToken())
                .ifPresent(rt -> {
                    rt.setRevoked(true);
                    refreshTokenRepository.save(rt);
                });
    }

    @Transactional(readOnly = true)
    public AuthResponse.UserInfo currentUser() {
        UserPrincipal principal = SecurityContextUtils.getCurrentPrincipal();
        return toUserInfo(principal);
    }

    private RefreshToken issueRefreshToken(User user) {
        byte[] randomBytes = new byte[48];
        SECURE_RANDOM.nextBytes(randomBytes);
        String tokenValue = Base64.getUrlEncoder().withoutPadding().encodeToString(randomBytes);

        RefreshToken entity = RefreshToken.builder()
                .user(user)
                .token(tokenValue)
                .expiresAt(Instant.now().plusMillis(appProperties.getJwt().getRefreshTokenExpirationMs()))
                .revoked(false)
                .createdAt(Instant.now())
                .build();
        return refreshTokenRepository.save(entity);
    }

    private AuthResponse buildAuthResponse(UserPrincipal principal, String accessToken, String refreshToken) {
        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .expiresInMs(appProperties.getJwt().getAccessTokenExpirationMs())
                .user(toUserInfo(principal))
                .build();
    }

    private AuthResponse.UserInfo toUserInfo(UserPrincipal principal) {
        return AuthResponse.UserInfo.builder()
                .id(principal.getUserId())
                .organizationId(principal.getOrganizationId())
                .username(principal.getUsername())
                .fullName(principal.getFullName())
                .superAdmin(principal.isSuperAdmin())
                .hostelRoles(principal.getHostelRoles())
                .hostelPermissions(principal.getHostelPermissions())
                .build();
    }
}
