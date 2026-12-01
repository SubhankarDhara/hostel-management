package com.hostel.room.entity;

import com.hostel.common.audit.BaseAuditEntity;
import com.hostel.room.enums.InventoryStatus;
import com.hostel.room.enums.RoomType;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "rooms")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Room extends BaseAuditEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "hostel_id", nullable = false)
    private Long hostelId;

    @Column(name = "building_id", nullable = false)
    private Long buildingId;

    @Column(name = "floor_id", nullable = false)
    private Long floorId;

    @Column(name = "room_number", nullable = false, length = 50)
    private String roomNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "room_type", nullable = false, length = 30)
    private RoomType roomType;

    @Column(name = "capacity", nullable = false)
    private int capacity;

    @Builder.Default
    @Column(name = "monthly_rent", nullable = false, precision = 12, scale = 2)
    private BigDecimal monthlyRent = BigDecimal.ZERO;

    @Builder.Default
    @Column(name = "ac_available", nullable = false)
    private boolean acAvailable = false;

    @Builder.Default
    @Column(name = "attached_bath", nullable = false)
    private boolean attachedBath = false;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private InventoryStatus status = InventoryStatus.AVAILABLE;

    @Column(name = "remarks", length = 500)
    private String remarks;
}
