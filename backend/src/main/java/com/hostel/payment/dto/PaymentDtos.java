package com.hostel.payment.dto;

import com.hostel.fee.enums.StudentFeeStatus;
import com.hostel.payment.enums.PaymentMethod;
import com.hostel.payment.enums.PaymentStatus;
import com.hostel.payment.enums.RefundStatus;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;

public class PaymentDtos {

    @Data
    public static class RecordPaymentRequest {
        @NotNull(message = "Hostel id is required")
        private Long hostelId;

        @NotNull(message = "Student fee id is required")
        private Long studentFeeId;

        @NotNull(message = "Amount is required")
        @DecimalMin(value = "0.01", message = "Payment amount must be greater than zero")
        private BigDecimal amount;

        @NotNull(message = "Payment method is required")
        private PaymentMethod paymentMethod;

        private String transactionReference;
        private String remarks;
    }

    @Data
    public static class RefundRequest {
        @NotNull(message = "Amount is required")
        @DecimalMin(value = "0.01", message = "Refund amount must be greater than zero")
        private BigDecimal amount;

        @NotNull(message = "Refund method is required")
        private PaymentMethod refundMethod;

        @NotBlank(message = "Refund reason is required")
        private String reason;
    }

    @Data
    public static class PaymentResponse {
        private Long id;
        private Long hostelId;
        private Long studentId;
        private Long studentFeeId;
        private String receiptNumber;
        private BigDecimal amount;
        private PaymentMethod paymentMethod;
        private String transactionReference;
        private Instant paymentDate;
        private PaymentStatus status;
        private String remarks;
        private BigDecimal updatedFeeBalance;
        private StudentFeeStatus updatedFeeStatus;
    }

    @Data
    public static class RefundResponse {
        private Long id;
        private Long hostelId;
        private Long studentId;
        private Long paymentId;
        private String refundNumber;
        private BigDecimal amount;
        private PaymentMethod refundMethod;
        private String reason;
        private RefundStatus status;
        private Instant refundDate;
    }
}
