package com.hostel.auth.controller;

import com.hostel.auth.dto.*;
import com.hostel.auth.service.AuthService;
import com.hostel.common.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "JWT login, student signup, token refresh, logout, and current session profile")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    @Operation(summary = "Authenticate user and issue JWT tokens")
    public ApiResponse<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ApiResponse.ok("Login successful", authService.login(request));
    }

    @PostMapping("/signup")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Register a new student portal account and issue JWT tokens")
    public ApiResponse<AuthResponse> signup(@Valid @RequestBody SignupRequest request) {
        return ApiResponse.ok("Account created successfully", authService.signup(request));
    }

    @GetMapping("/public-hostels")
    @Operation(summary = "List active hostels available for public signup")
    public ApiResponse<List<PublicHostelInfo>> publicHostels() {
        return ApiResponse.ok(authService.listPublicHostels());
    }

    @PostMapping("/refresh")
    @Operation(summary = "Rotate refresh token and issue new access token")
    public ApiResponse<AuthResponse> refresh(@Valid @RequestBody RefreshTokenRequest request) {
        return ApiResponse.ok(authService.refresh(request));
    }

    @PostMapping("/logout")
    @Operation(summary = "Revoke refresh token")
    public ApiResponse<Void> logout(@Valid @RequestBody RefreshTokenRequest request) {
        authService.logout(request);
        return ApiResponse.okMessage("Logged out successfully");
    }

    @GetMapping("/me")
    @Operation(summary = "Get authenticated user details and hostel-scoped roles/permissions")
    public ApiResponse<AuthResponse.UserInfo> me() {
        return ApiResponse.ok(authService.currentUser());
    }
}
