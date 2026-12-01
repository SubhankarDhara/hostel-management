package com.hostel.user.controller;

import com.hostel.common.response.ApiResponse;
import com.hostel.user.dto.UserDtos;
import com.hostel.user.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/roles")
@RequiredArgsConstructor
@Tag(name = "Roles & Permissions", description = "System roles and module permissions catalog")
public class RoleController {

    private final UserService userService;

    @GetMapping
    @Operation(summary = "List available roles and their permissions")
    public ApiResponse<List<UserDtos.RoleResponse>> listRoles() {
        return ApiResponse.ok(userService.listRoles());
    }
}
