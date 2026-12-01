package com.hostel.fee.dto;

import com.hostel.fee.enums.BillingCycle;
import com.hostel.fee.enums.FeeCategory;
import com.hostel.fee.enums.StudentFeeStatus;
import com.hostel.room.enums.RoomType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

public class FeeDtos {

    @Data
    public static class CreateFeeTypeRequest {
        @NotNull(message = "Hostel id is required")
        private Long hostelId;

        @NotBlank(message = "Fee type code is required")
        private String code;

        @NotBlank(message = "Fee type name is required")
        private String name;

        @NotNull(message = "Category is required")
        private FeeCategory category;

        private String description;
    }

    @Data
    public static class CreateFeeStructureRequest {
        @NotNull(message = "Hostel id is required")
        private Long hostelId;

        @NotNull(message = "Fee type id is required")
        private Long feeTypeId;

        private RoomType roomType;
        private BillingCycle billingCycle = BillingCycle.MONTHLY;

        @NotNull
        @DecimalMin("0.00")
        private BigDecimal amount;

        @NotNull(message = "Effective from date is required")
        private LocalDate effectiveFrom;

        private LocalDate effectiveTo;
    }

    @Data
    public static class CreateStudentFeeRequest {
        @NotNull(message = "Hostel id is required")
        private Long hostelId;

        @NotNull(message = "Student id is required")
        private Long studentId;

        private Long admissionId;

        @NotNull(message = "Fee type id is required")
        private Long feeTypeId;

        private String invoiceNumber;

        @Pattern(regexp = "^\\d{4}-\\d{2}$", message = "Billing month must be YYYY-MM")
        private String billingMonth;

        @NotNull(message = "Due date is required")
        private LocalDate dueDate;

        @NotNull
        @DecimalMin("0.00")
        private BigDecimal baseAmount;

        @DecimalMin("0.00")
        private BigDecimal discountAmount = BigDecimal.ZERO;

        @DecimalMin("0.00")
        private BigDecimal penaltyAmount = BigDecimal.ZERO;

        private String remarks;
    }

    @Data
    public static class GenerateMonthlyFeesRequest {
        @NotNull(message = "Hostel id is required")
        private Long hostelId;

        @NotNull(message = "Fee type id is required")
        private Long feeTypeId;

        @NotBlank(message = "Billing month is required")
        @Pattern(regexp = "^\\d{4}-\\d{2}$", message = "Billing month must be YYYY-MM")
        private String billingMonth;

        @NotNull(message = "Due date is required")
        private LocalDate dueDate;
    }

    @Data
    public static class AdjustStudentFeeRequest {
        @DecimalMin("0.00")
        private BigDecimal discountAmount;

        @DecimalMin("0.00")
        private BigDecimal penaltyAmount;

        private String remarks;
    }

    @Data
    public static class FeeTypeResponse {
        private Long id;
        private Long hostelId;
        private String code;
        private String name;
        private FeeCategory category;
        private String description;
        private boolean active;
    }

    @Data
    public static class FeeStructureResponse {
        private Long id;
        private Long hostelId;
        private Long feeTypeId;
        private RoomType roomType;
        private BillingCycle billingCycle;
        private BigDecimal amount;
        private LocalDate effectiveFrom;
        private LocalDate effectiveTo;
        private boolean active;
    }

    @Data
    public static class StudentFeeResponse {
        private Long id;
        private Long hostelId;
        private Long studentId;
        private Long admissionId;
        private Long feeTypeId;
        private String invoiceNumber;
        private String billingMonth;
        private LocalDate dueDate;
        private BigDecimal baseAmount;
        private BigDecimal discountAmount;
        private BigDecimal penaltyAmount;
        private BigDecimal netAmount;
        private BigDecimal paidAmount;
        private BigDecimal balanceAmount;
        private StudentFeeStatus status;
        private String remarks;
    }

    @Data
    public static class MonthlyGenerationSummary {
        private String billingMonth;
        private int generatedCount;
        private int skippedCount;
    }
}
