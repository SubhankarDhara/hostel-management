package com.hostel.admission.dto;

import com.hostel.admission.enums.AdmissionStatus;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

public class AdmissionDtos {

    @Data
    public static class CreateAdmissionRequest {
        @NotNull(message = "Hostel id is required")
        private Long hostelId;

        @NotNull(message = "Student id is required")
        private Long studentId;

        @NotBlank(message = "Admission number is required")
        private String admissionNumber;

        private LocalDate applicationDate = LocalDate.now();
        private LocalDate expectedCheckInDate;
        private LocalDate expectedCheckOutDate;

        @DecimalMin("0.00")
        private BigDecimal securityDeposit = BigDecimal.ZERO;

        @DecimalMin("0.00")
        private BigDecimal monthlyFee = BigDecimal.ZERO;

        private boolean agreementSigned = false;
        private String remarks;
    }

    @Data
    public static class DecisionRequest {
        @NotNull(message = "Decision is required (APPROVED, REJECTED, RETURNED)")
        private AdmissionStatus decision;
        private String remarks;
        private Boolean agreementSigned;
    }

    @Data
    public static class AdmissionResponse {
        private Long id;
        private Long hostelId;
        private Long studentId;
        private String admissionNumber;
        private LocalDate applicationDate;
        private LocalDate expectedCheckInDate;
        private LocalDate expectedCheckOutDate;
        private LocalDate actualCheckInDate;
        private LocalDate actualCheckOutDate;
        private BigDecimal securityDeposit;
        private BigDecimal monthlyFee;
        private boolean agreementSigned;
        private AdmissionStatus status;
        private String remarks;
        private Long approvedBy;
        private Instant approvedAt;
    }
}
