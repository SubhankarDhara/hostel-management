package com.hostel.fee.entity;

import com.hostel.common.audit.BaseAuditEntity;
import com.hostel.fee.enums.FeeCategory;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "fee_types")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FeeType extends BaseAuditEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "hostel_id", nullable = false)
    private Long hostelId;

    @Column(name = "code", nullable = false, length = 50)
    private String code;

    @Column(name = "name", nullable = false, length = 150)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "category", nullable = false, length = 40)
    private FeeCategory category;

    @Column(name = "description", length = 500)
    private String description;

    @Builder.Default
    @Column(name = "active", nullable = false)
    private boolean active = true;
}
