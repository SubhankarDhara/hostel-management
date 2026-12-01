package com.hostel.allocation.entity;

import com.hostel.allocation.enums.CheckEventType;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "checkin_checkout")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CheckinCheckout {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "hostel_id", nullable = false)
    private Long hostelId;

    @Column(name = "admission_id", nullable = false)
    private Long admissionId;

    @Column(name = "student_id", nullable = false)
    private Long studentId;

    @Column(name = "allocation_id")
    private Long allocationId;

    @Enumerated(EnumType.STRING)
    @Column(name = "event_type", nullable = false, length = 30)
    private CheckEventType eventType;

    @Builder.Default
    @Column(name = "event_timestamp", nullable = false)
    private Instant eventTimestamp = Instant.now();

    @Column(name = "remarks", length = 500)
    private String remarks;

    @Column(name = "recorded_by")
    private Long recordedBy;

    @Builder.Default
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();
}
