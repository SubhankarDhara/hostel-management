package com.hostel.room.entity;

import com.hostel.common.audit.BaseAuditEntity;
import com.hostel.room.enums.InventoryStatus;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "beds")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Bed extends BaseAuditEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "hostel_id", nullable = false)
    private Long hostelId;

    @Column(name = "room_id", nullable = false)
    private Long roomId;

    @Column(name = "bed_code", nullable = false, length = 50)
    private String bedCode;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private InventoryStatus status = InventoryStatus.AVAILABLE;

    @Column(name = "remarks", length = 255)
    private String remarks;
}
