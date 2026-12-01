package com.hostel.user.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

public class UserDtos {

    @Data
    public static class CreateUserRequest {
        private Long organizationId = 1L;

        @NotBlank(message = "Username is required")
        @Size(min = 3, max = 100)
        private String username;

        @NotBlank(message = "Email is required")
        @Email(message = "Valid email is required")
        private String email;

        @NotBlank(message = "Password is required")
        @Size(min = 6, max = 100)
        private String password;

        @NotBlank(message = "Full name is required")
        private String fullName;

        private String phone;
        private boolean superAdmin = false;
        private Long initialHostelId;
        private String initialRoleCode;
    }

    @Data
    public static class UpdateUserRequest {
        @Email(message = "Valid email is required")
        private String email;
        private String fullName;
        private String phone;
        private String status;
    }

    @Data
    public static class AssignHostelRoleRequest {
        @NotNull(message = "Hostel id is required")
        private Long hostelId;

        @NotBlank(message = "Role code is required")
        private String roleCode;
    }

    @Data
    public static class UserResponse {
        private Long id;
        private Long organizationId;
        private String username;
        private String email;
        private String fullName;
        private String phone;
        private boolean superAdmin;
        private String status;
    }

    @Data
    public static class HostelRoleResponse {
        private Long id;
        private Long userId;
        private String username;
        private String fullName;
        private Long hostelId;
        private String roleCode;
        private String roleName;
        private boolean active;
    }

    @Data
    public static class RoleResponse {
        private Long id;
        private String code;
        private String name;
        private String description;
        private java.util.Set<String> permissions;
    }
}
