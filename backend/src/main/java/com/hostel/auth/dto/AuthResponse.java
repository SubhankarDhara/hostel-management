package com.hostel.auth.dto;

import lombok.Builder;
import lombok.Data;

import java.util.Map;
import java.util.Set;

@Data
@Builder
public class AuthResponse {
    private String accessToken;
    private String refreshToken;
    private String tokenType;
    private long expiresInMs;
    private UserInfo user;

    @Data
    @Builder
    public static class UserInfo {
        private Long id;
        private Long organizationId;
        private String username;
        private String fullName;
        private boolean superAdmin;
        private Map<Long, Set<String>> hostelRoles;
        private Map<Long, Set<String>> hostelPermissions;
    }
}
