package com.hostel.fee.controller;

import com.hostel.common.response.ApiResponse;
import com.hostel.common.response.PageResponse;
import com.hostel.fee.dto.FeeDtos;
import com.hostel.fee.enums.StudentFeeStatus;
import com.hostel.fee.service.FeeService;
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
@RequestMapping("/api/fees")
@RequiredArgsConstructor
@Tag(name = "Fees & Dues", description = "Fee types, fee structures, monthly fee generation, and student dues")
public class FeeController {

    private final FeeService feeService;

    @PostMapping("/types")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create fee type")
    public ApiResponse<FeeDtos.FeeTypeResponse> createFeeType(@Valid @RequestBody FeeDtos.CreateFeeTypeRequest request) {
        return ApiResponse.ok("Fee type created", feeService.createFeeType(request));
    }

    @GetMapping("/types")
    @Operation(summary = "List active fee types for a hostel")
    public ApiResponse<List<FeeDtos.FeeTypeResponse>> listFeeTypes(@RequestParam Long hostelId) {
        return ApiResponse.ok(feeService.listFeeTypes(hostelId));
    }

    @PostMapping("/structures")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create fee structure")
    public ApiResponse<FeeDtos.FeeStructureResponse> createFeeStructure(@Valid @RequestBody FeeDtos.CreateFeeStructureRequest request) {
        return ApiResponse.ok("Fee structure created", feeService.createFeeStructure(request));
    }

    @GetMapping("/structures")
    @Operation(summary = "List active fee structures for a hostel")
    public ApiResponse<List<FeeDtos.FeeStructureResponse>> listFeeStructures(@RequestParam Long hostelId) {
        return ApiResponse.ok(feeService.listFeeStructures(hostelId));
    }

    @PostMapping("/student-dues")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a student fee invoice/due")
    public ApiResponse<FeeDtos.StudentFeeResponse> createStudentFee(@Valid @RequestBody FeeDtos.CreateStudentFeeRequest request) {
        return ApiResponse.ok("Student fee created", feeService.createStudentFee(request));
    }

    @PostMapping("/generate-monthly")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Generate monthly room rent dues for all active allocations in a hostel")
    public ApiResponse<FeeDtos.MonthlyGenerationSummary> generateMonthly(@Valid @RequestBody FeeDtos.GenerateMonthlyFeesRequest request) {
        return ApiResponse.ok("Monthly fees generated", feeService.generateMonthlyRentFees(request));
    }

    @PatchMapping("/student-dues/{id}/adjust")
    @Operation(summary = "Adjust discount or penalty on a student fee record")
    public ApiResponse<FeeDtos.StudentFeeResponse> adjustStudentFee(
            @PathVariable Long id,
            @Valid @RequestBody FeeDtos.AdjustStudentFeeRequest request
    ) {
        return ApiResponse.ok("Student fee adjusted", feeService.adjustStudentFee(id, request));
    }

    @GetMapping("/student-dues")
    @Operation(summary = "List student fee records")
    public ApiResponse<PageResponse<FeeDtos.StudentFeeResponse>> listStudentFees(
            @RequestParam Long hostelId,
            @RequestParam(required = false) Long studentId,
            @RequestParam(required = false) StudentFeeStatus status,
            @PageableDefault(size = 20) Pageable pageable
    ) {
        return ApiResponse.ok(feeService.listStudentFees(hostelId, studentId, status, pageable));
    }
}
