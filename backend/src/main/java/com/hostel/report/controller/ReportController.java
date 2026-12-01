package com.hostel.report.controller;

import com.hostel.common.response.ApiResponse;
import com.hostel.report.dto.ReportDtos;
import com.hostel.report.service.ReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Tag(name = "Dashboard & Reports", description = "Hostel KPI summary, occupancy, fee collections, and outstanding dues reports")
public class ReportController {

    private final ReportService reportService;

    @GetMapping("/dashboard/summary")
    @Operation(summary = "Get operational dashboard KPIs for a hostel")
    public ApiResponse<ReportDtos.DashboardSummary> getDashboardSummary(@RequestParam Long hostelId) {
        return ApiResponse.ok(reportService.getDashboardSummary(hostelId));
    }

    @GetMapping("/reports/occupancy")
    @Operation(summary = "Get bed and room occupancy report")
    public ApiResponse<ReportDtos.OccupancyReport> getOccupancyReport(@RequestParam Long hostelId) {
        return ApiResponse.ok(reportService.getOccupancyReport(hostelId));
    }

    @GetMapping("/reports/fee-collections")
    @Operation(summary = "Get fee collection report for a date range")
    public ApiResponse<ReportDtos.FeeCollectionReport> getFeeCollectionReport(
            @RequestParam Long hostelId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate
    ) {
        return ApiResponse.ok(reportService.getFeeCollectionReport(hostelId, fromDate, toDate));
    }

    @GetMapping("/reports/outstanding-fees")
    @Operation(summary = "Get outstanding student fees report")
    public ApiResponse<ReportDtos.OutstandingFeesReport> getOutstandingFeesReport(@RequestParam Long hostelId) {
        return ApiResponse.ok(reportService.getOutstandingFeesReport(hostelId));
    }
}
