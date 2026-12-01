package com.hostel.admission.controller;

import com.hostel.admission.dto.AdmissionDtos;
import com.hostel.admission.enums.AdmissionStatus;
import com.hostel.admission.service.AdmissionService;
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

@RestController
@RequestMapping("/api/admissions")
@RequiredArgsConstructor
@Tag(name = "Admissions", description = "Admission applications and approval workflow")
public class AdmissionController {

    private final AdmissionService admissionService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create an admission application")
    public ApiResponse<AdmissionDtos.AdmissionResponse> createAdmission(@Valid @RequestBody AdmissionDtos.CreateAdmissionRequest request) {
        return ApiResponse.ok("Admission application created", admissionService.createAdmission(request));
    }

    @PostMapping("/{id}/decision")
    @Operation(summary = "Approve, reject, or return an admission application")
    public ApiResponse<AdmissionDtos.AdmissionResponse> decide(
            @PathVariable Long id,
            @Valid @RequestBody AdmissionDtos.DecisionRequest request
    ) {
        return ApiResponse.ok("Admission decision recorded", admissionService.decide(id, request));
    }

    @GetMapping
    @Operation(summary = "List admissions in a hostel")
    public ApiResponse<PageResponse<AdmissionDtos.AdmissionResponse>> listAdmissions(
            @RequestParam Long hostelId,
            @RequestParam(required = false) AdmissionStatus status,
            @PageableDefault(size = 20) Pageable pageable
    ) {
        return ApiResponse.ok(admissionService.listAdmissions(hostelId, status, pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get admission details")
    public ApiResponse<AdmissionDtos.AdmissionResponse> getAdmission(@PathVariable Long id) {
        return ApiResponse.ok(admissionService.getAdmission(id));
    }
}
