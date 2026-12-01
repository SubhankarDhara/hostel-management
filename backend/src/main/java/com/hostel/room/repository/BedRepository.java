package com.hostel.room.repository;

import com.hostel.room.entity.Bed;
import com.hostel.room.enums.InventoryStatus;
import com.hostel.room.enums.RoomType;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface BedRepository extends JpaRepository<Bed, Long> {

    List<Bed> findByRoomIdOrderByBedCodeAsc(Long roomId);

    boolean existsByRoomIdAndBedCodeIgnoreCase(Long roomId, String bedCode);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT b FROM Bed b WHERE b.id = :id")
    Optional<Bed> findByIdForUpdate(@Param("id") Long id);

    @Query("""
            SELECT b FROM Bed b
            JOIN Room r ON r.id = b.roomId
            WHERE b.hostelId = :hostelId
              AND b.status = com.hostel.room.enums.InventoryStatus.AVAILABLE
              AND r.status IN (com.hostel.room.enums.InventoryStatus.AVAILABLE, com.hostel.room.enums.InventoryStatus.OCCUPIED)
              AND (:buildingId IS NULL OR r.buildingId = :buildingId)
              AND (:floorId IS NULL OR r.floorId = :floorId)
              AND (:roomType IS NULL OR r.roomType = :roomType)
            ORDER BY r.roomNumber ASC, b.bedCode ASC
            """)
    List<Bed> findAvailableBeds(
            @Param("hostelId") Long hostelId,
            @Param("buildingId") Long buildingId,
            @Param("floorId") Long floorId,
            @Param("roomType") RoomType roomType
    );

    long countByRoomIdAndStatus(Long roomId, InventoryStatus status);
    long countByHostelId(Long hostelId);
    long countByHostelIdAndStatus(Long hostelId, InventoryStatus status);
}
