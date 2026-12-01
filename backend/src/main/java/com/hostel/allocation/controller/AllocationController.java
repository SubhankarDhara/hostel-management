package com.hostel.allocation.controller;

import com.hostel.allocation.dto.AllocationDtos;
import com.hostel.allocation.enums.AllocationStatus;
import com.hostel.allocation.service.AllocationService;
import com.hostel.common.response.ApiResponse;
import com.hostel.common.response.PageResponse;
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
@RequestMapping("/api/allocations")
@RequiredArgsConstructor
@Tag(name = "Allocations", description = "Bed allocation, room transfer, check-in, and check-out workflows")
public class AllocationController {

    private final AllocationService allocationService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Allocate a bed to an approved admission")
    public ApiResponse<AllocationDtos.AllocationResponse> allocateBed(@Valid @RequestBody AllocationDtos.AllocateBedRequest request) {
        return ApiResponse.ok("Bed allocated", allocationService.allocateBed(request));
    }

    @PostMapping("/{id}/transfer")
    @Operation(summary = "Transfer student to a different bed")
    public ApiResponse<AllocationDtos.AllocationResponse> transferBed(
            @PathVariable Long id,
            @Valid @RequestBody AllocationDtos.TransferBedRequest request
    ) {
        return ApiResponse.ok("Bed transferred", allocationService.transferBed(id, request));
    }

    @PostMapping("/{id}/checkout")
    @Operation(summary = "Check out student and release bed")
    public ApiResponse<AllocationDtos.AllocationResponse> checkout(
            @PathVariable Long id,
            @RequestBody(required = false) AllocationDtos.CheckoutRequest request
    ) {
        return ApiResponse.ok("Checked out successfully", allocationService.checkout(id, request));
    }

    @GetMapping
    @Operation(summary = "List bed allocations in a hostel")
    public ApiResponse<PageResponse<AllocationDtos.AllocationResponse>> listAllocations(
            @RequestParam Long hostelId,
            @RequestParam(required = false) AllocationStatus status,
            @PageableDefault(size = 20) Pageable pageable
    ) {
        return ApiResponse.ok(allocationService.listAllocations(hostelId, status, pageable));
    }

    @GetMapping("/student/{studentId}/history")
    @Operation(summary = "Get bed allocation history for a student")
    public ApiResponse<List<AllocationDtos.AllocationResponse>> studentHistory(@PathVariable Long studentId) {
        return ApiResponse.ok(allocationService.getStudentAllocationHistory(studentId));
    }
}
