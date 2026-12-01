package com.hostel.payment.entity;

import com.hostel.common.audit.BaseAuditEntity;
import com.hostel.payment.enums.PaymentMethod;
import com.hostel.payment.enums.PaymentStatus;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "payments")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Payment extends BaseAuditEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "hostel_id", nullable = false)
    private Long hostelId;

    @Column(name = "student_id", nullable = false)
    private Long studentId;

    @Column(name = "student_fee_id", nullable = false)
    private Long studentFeeId;

    @Column(name = "receipt_number", nullable = false, length = 50)
    private String receiptNumber;

    @Column(name = "amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_method", nullable = false, length = 30)
    private PaymentMethod paymentMethod;

    @Column(name = "transaction_reference", length = 150)
    private String transactionReference;

    @Builder.Default
    @Column(name = "payment_date", nullable = false)
    private Instant paymentDate = Instant.now();

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private PaymentStatus status = PaymentStatus.POSTED;

    @Column(name = "remarks", length = 500)
    private String remarks;

    @Column(name = "collected_by")
    private Long collectedBy;
}
