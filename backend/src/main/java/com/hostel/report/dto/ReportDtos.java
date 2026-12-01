package com.hostel.report.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public class ReportDtos {

    @Data
    @Builder
    public static class DashboardSummary {
        private Long hostelId;
        private long totalActiveStudents;
        private long totalRooms;
        private long totalBeds;
        private long availableBeds;
        private long occupiedBeds;
        private long reservedBeds;
        private long maintenanceBeds;
        private double occupancyRatePercent;
        private BigDecimal monthlyCollections;
        private BigDecimal totalOutstandingFees;
        private long pendingAdmissions;
    }

    @Data
    @Builder
    public static class OccupancyReport {
        private Long hostelId;
        private long totalRooms;
        private long totalBeds;
        private long availableBeds;
        private long occupiedBeds;
        private long reservedBeds;
        private long maintenanceBeds;
        private double occupancyRatePercent;
    }

    @Data
    @Builder
    public static class FeeCollectionReport {
        private Long hostelId;
        private LocalDate fromDate;
        private LocalDate toDate;
        private long paymentCount;
        private BigDecimal totalCollected;
        private List<CollectionItem> items;
    }

    @Data
    @Builder
    public static class CollectionItem {
        private Long paymentId;
        private String receiptNumber;
        private Long studentId;
        private BigDecimal amount;
        private String paymentMethod;
        private Instant paymentDate;
    }

    @Data
    @Builder
    public static class OutstandingFeesReport {
        private Long hostelId;
        private long dueInvoiceCount;
        private BigDecimal totalOutstanding;
        private List<OutstandingItem> items;
    }

    @Data
    @Builder
    public static class OutstandingItem {
        private Long studentFeeId;
        private String invoiceNumber;
        private Long studentId;
        private LocalDate dueDate;
        private BigDecimal netAmount;
        private BigDecimal paidAmount;
        private BigDecimal balanceAmount;
        private String status;
    }
}
