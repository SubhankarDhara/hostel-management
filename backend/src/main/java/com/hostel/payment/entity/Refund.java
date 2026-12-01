package com.hostel.payment.entity;

import com.hostel.payment.enums.PaymentMethod;
import com.hostel.payment.enums.RefundStatus;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "refunds")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Refund {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "hostel_id", nullable = false)
    private Long hostelId;

    @Column(name = "student_id", nullable = false)
    private Long studentId;

    @Column(name = "payment_id")
    private Long paymentId;

    @Column(name = "refund_number", nullable = false, length = 50)
    private String refundNumber;

    @Column(name = "amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(name = "refund_method", nullable = false, length = 30)
    private PaymentMethod refundMethod;

    @Column(name = "reason", nullable = false, length = 500)
    private String reason;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private RefundStatus status = RefundStatus.COMPLETED;

    @Builder.Default
    @Column(name = "refund_date", nullable = false)
    private Instant refundDate = Instant.now();

    @Column(name = "processed_by")
    private Long processedBy;

    @Builder.Default
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    @Builder.Default
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt = Instant.now();
}
