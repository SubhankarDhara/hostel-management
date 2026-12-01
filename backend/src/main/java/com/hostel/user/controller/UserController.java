package com.hostel.user.controller;

import com.hostel.common.response.ApiResponse;
import com.hostel.common.response.PageResponse;
import com.hostel.user.dto.UserDtos;
import com.hostel.user.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Tag(name = "Users & Access", description = "User management and hostel-scoped role assignments")
public class UserController {

    private final UserService userService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a new user")
    public ApiResponse<UserDtos.UserResponse> createUser(@Valid @RequestBody UserDtos.CreateUserRequest request) {
        return ApiResponse.ok("User created", userService.createUser(request));
    }

    @GetMapping
    @Operation(summary = "List users (Super Admin)")
    public ApiResponse<PageResponse<UserDtos.UserResponse>> listUsers(
            @RequestParam(required = false) Long organizationId,
            @PageableDefault(size = 20) Pageable pageable
    ) {
        return ApiResponse.ok(userService.listUsers(organizationId, pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get user by id")
    public ApiResponse<UserDtos.UserResponse> getUser(@PathVariable Long id) {
        return ApiResponse.ok(userService.getUser(id));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update user")
    public ApiResponse<UserDtos.UserResponse> updateUser(
            @PathVariable Long id,
            @Valid @RequestBody UserDtos.UpdateUserRequest request
    ) {
        return ApiResponse.ok("User updated", userService.updateUser(id, request));
    }

    @PostMapping("/{id}/hostel-roles")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Assign a role to a user for a specific hostel")
    public ApiResponse<UserDtos.HostelRoleResponse> assignHostelRole(
            @PathVariable Long id,
            @Valid @RequestBody UserDtos.AssignHostelRoleRequest request
    ) {
        return ApiResponse.ok("Role assigned", userService.assignHostelRole(id, request));
    }

    @GetMapping("/hostel/{hostelId}")
    @Operation(summary = "List active user-role assignments for a hostel")
    public ApiResponse<List<UserDtos.HostelRoleResponse>> listHostelUsers(@PathVariable Long hostelId) {
        return ApiResponse.ok(userService.listHostelUsers(hostelId));
    }

    @DeleteMapping("/hostel/{hostelId}/assignments/{assignmentId}")
    @Operation(summary = "Deactivate a user's role assignment in a hostel")
    public ApiResponse<Void> revokeHostelRole(@PathVariable Long hostelId, @PathVariable Long assignmentId) {
        userService.revokeHostelRole(hostelId, assignmentId);
        return ApiResponse.okMessage("Hostel role assignment deactivated");
    }
}
