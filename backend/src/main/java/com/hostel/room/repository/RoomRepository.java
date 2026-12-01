package com.hostel.room.repository;

import com.hostel.room.entity.Room;
import com.hostel.room.enums.InventoryStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RoomRepository extends JpaRepository<Room, Long> {
    boolean existsByFloorIdAndRoomNumberIgnoreCase(Long floorId, String roomNumber);
    Page<Room> findByHostelId(Long hostelId, Pageable pageable);
    List<Room> findByFloorIdOrderByRoomNumberAsc(Long floorId);
    long countByHostelId(Long hostelId);
    long countByHostelIdAndStatus(Long hostelId, InventoryStatus status);
}
