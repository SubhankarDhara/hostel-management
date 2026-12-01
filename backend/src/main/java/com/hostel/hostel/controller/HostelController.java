package com.hostel.hostel.controller;

import com.hostel.common.response.ApiResponse;
import com.hostel.common.response.PageResponse;
import com.hostel.hostel.dto.HostelDtos;
import com.hostel.hostel.service.HostelService;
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
@RequestMapping("/api/hostels")
@RequiredArgsConstructor
@Tag(name = "Hostels", description = "Multi-hostel branch management and hostel settings")
public class HostelController {

    private final HostelService hostelService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a new hostel branch (Super Admin)")
    public ApiResponse<HostelDtos.HostelResponse> createHostel(@Valid @RequestBody HostelDtos.CreateHostelRequest request) {
        return ApiResponse.ok("Hostel created", hostelService.createHostel(request));
    }

    @GetMapping
    @Operation(summary = "List accessible hostels")
    public ApiResponse<PageResponse<HostelDtos.HostelResponse>> listHostels(@PageableDefault(size = 20) Pageable pageable) {
        return ApiResponse.ok(hostelService.listHostels(pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get hostel details")
    public ApiResponse<HostelDtos.HostelResponse> getHostel(@PathVariable Long id) {
        return ApiResponse.ok(hostelService.getHostel(id));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update hostel details")
    public ApiResponse<HostelDtos.HostelResponse> updateHostel(
            @PathVariable Long id,
            @Valid @RequestBody HostelDtos.UpdateHostelRequest request
    ) {
        return ApiResponse.ok("Hostel updated", hostelService.updateHostel(id, request));
    }

    @GetMapping("/{hostelId}/settings")
    @Operation(summary = "List hostel configuration settings")
    public ApiResponse<List<HostelDtos.SettingResponse>> listSettings(@PathVariable Long hostelId) {
        return ApiResponse.ok(hostelService.listSettings(hostelId));
    }

    @PutMapping("/{hostelId}/settings")
    @Operation(summary = "Create or update a hostel setting")
    public ApiResponse<HostelDtos.SettingResponse> upsertSetting(
            @PathVariable Long hostelId,
            @Valid @RequestBody HostelDtos.UpsertSettingRequest request
    ) {
        return ApiResponse.ok("Setting saved", hostelService.upsertSetting(hostelId, request));
    }
}
